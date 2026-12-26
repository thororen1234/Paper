package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class ConnectionEdits {

    private ConnectionEdits() {
    }

    public static void addNetworkQueue(final Source source) {
        source.insert("tail Connection", """

            // Paper start - Optimize network
            public void clearPacketQueue() {
                final net.minecraft.server.level.ServerPlayer player = getPlayer();
                for (final Consumer<Connection> queuedAction : this.pendingActions) {
                    if (queuedAction instanceof PacketSendAction packetSendAction) {
                        final Packet<?> packet = packetSendAction.packet;
                        if (packet.hasFinishListener()) {
                            packet.onPacketDispatchFinish(player, null);
                        }
                    }
                }
                this.pendingActions.clear();
            }

            private static class InnerUtil { // Attempt to hide these methods from ProtocolLib, so it doesn't accidently pick them up.

                @Nullable
                private static java.util.List<Packet<?>> buildExtraPackets(final Packet<?> packet) {
                    final java.util.List<Packet<?>> extra = packet.getExtraPackets();
                    if (extra == null || extra.isEmpty()) {
                        return null;
                    }

                    final java.util.List<Packet<?>> ret = new java.util.ArrayList<>(1 + extra.size());
                    buildExtraPackets0(extra, ret);
                    return ret;
                }

                private static void buildExtraPackets0(final java.util.List<Packet<?>> extraPackets, final java.util.List<Packet<?>> into) {
                    for (final Packet<?> extra : extraPackets) {
                        into.add(extra);
                        final java.util.List<Packet<?>> extraExtra = extra.getExtraPackets();
                        if (extraExtra != null && !extraExtra.isEmpty()) {
                            buildExtraPackets0(extraExtra, into);
                        }
                    }
                }

                private static boolean canSendImmediate(final Connection networkManager, final net.minecraft.network.protocol.Packet<?> packet) {
                    return networkManager.isPending || networkManager.packetListener.protocol() != ConnectionProtocol.PLAY ||
                        packet instanceof net.minecraft.network.protocol.common.ClientboundKeepAlivePacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundPlayerChatPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundClearTitlesPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundSoundEntityPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundStopSoundPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundBossEventPacket;
                }
            }

            private static class WrappedConsumer implements Consumer<Connection> {
                private final Consumer<Connection> delegate;
                private final java.util.concurrent.atomic.AtomicBoolean consumed = new java.util.concurrent.atomic.AtomicBoolean(false);

                private WrappedConsumer(final Consumer<Connection> delegate) {
                    this.delegate = delegate;
                }

                @Override
                public void accept(final Connection connection) {
                    this.delegate.accept(connection);
                }

                public boolean tryMarkConsumed() {
                    return consumed.compareAndSet(false, true);
                }

                public boolean isConsumed() {
                    return consumed.get();
                }
            }

            private static final class PacketSendAction extends WrappedConsumer {
                private final Packet<?> packet;

                private PacketSendAction(final Packet<?> packet, @Nullable final PacketSendListener packetSendListener, final boolean flush) {
                    super(connection -> connection.sendPacket(packet, packetSendListener, flush));
                    this.packet = packet;
                }
            }
            // Paper end - Optimize network
        """);
    }

    public static void limitIncomingPackets(final Source source) {
        source.insert("before Connection/channelRead0(ChannelHandlerContext, Packet<?>)/call shouldHandleMessage", """
                        // Paper start - packet limiter
                        if (this.stopReadingPackets) {
                            return;
                        }
                        if (this.allPacketCounts != null ||
                            io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.overrides.containsKey(packet.getClass())) {
                            long time = System.nanoTime();
                            synchronized (PACKET_LIMIT_LOCK) {
                                if (this.allPacketCounts != null) {
                                    this.allPacketCounts.updateAndAdd(1, time);
                                    if (this.allPacketCounts.getRate() >= io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.allPackets.maxPacketRate()) {
                                        this.killForPacketSpam();
                                        return;
                                    }
                                }

                                for (Class<?> check = packet.getClass(); check != Object.class; check = check.getSuperclass()) {
                                    io.papermc.paper.configuration.GlobalConfiguration.PacketLimiter.PacketLimit packetSpecificLimit =
                                        io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.overrides.get(check);
                                    if (packetSpecificLimit == null || !packetSpecificLimit.isEnabled()) {
                                        continue;
                                    }
                                    io.papermc.paper.util.IntervalledCounter counter = this.packetSpecificLimits.computeIfAbsent((Class)check, (clazz) -> {
                                        return new io.papermc.paper.util.IntervalledCounter((long)(packetSpecificLimit.interval() * 1.0e9));
                                    });
                                    counter.updateAndAdd(1, time);
                                    if (counter.getRate() >= packetSpecificLimit.maxPacketRate()) {
                                        switch (packetSpecificLimit.action()) {
                                            case DROP:
                                                return;
                                            case KICK:
                                                String deobfedPacketName = io.papermc.paper.util.ObfHelper.INSTANCE.deobfClassName(check.getName());

                                                String playerName;
                                                if (this.packetListener instanceof net.minecraft.server.network.ServerCommonPacketListenerImpl impl) {
                                                    playerName = impl.getOwner().getName();
                                                } else {
                                                    playerName = this.getLoggableAddress(net.minecraft.server.MinecraftServer.getServer().logIPs());
                                                }

                                                Connection.LOGGER.warn("{} kicked for packet spamming: {}", playerName, deobfedPacketName.substring(deobfedPacketName.lastIndexOf(".") + 1));
                                                this.killForPacketSpam();
                                                return;
                                        }
                                    }
                                }
                            }
                        }
                        // Paper end - packet limiter
        """);
    }
}
