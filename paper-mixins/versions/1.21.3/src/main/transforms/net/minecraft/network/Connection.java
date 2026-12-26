package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Connection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Connection/new NioEventLoopGroup", """
                return new NioEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Client IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()); // Paper
        """);
        source.replace("Connection/new EpollEventLoopGroup", """
                return new EpollEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Epoll Client IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()); // Paper
        """);
        source.replace("Connection/new DefaultEventLoopGroup", """
                return new DefaultEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Local Client IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()); // Paper
        """);
        source.replace("Connection/use Queue", """
            private final Queue<WrappedConsumer> pendingActions = Queues.newConcurrentLinkedQueue(); // Paper
        """);
        source.insert("after Connection/hostname", """
            // Paper start - NetworkClient implementation
            public int protocolVersion;
            public java.net.InetSocketAddress virtualHost;
            private static boolean enableExplicitFlush = Boolean.getBoolean("paper.explicit-flush"); // Paper - Disable explicit network manager flushing
            // Paper end
            // Paper start - Optimize network
            public boolean isPending = true;
            public boolean queueImmunity;
            // Paper end - Optimize network

            // Paper start - add utility methods
            public final net.minecraft.server.level.ServerPlayer getPlayer() {
                if (this.packetListener instanceof net.minecraft.server.network.ServerGamePacketListenerImpl impl) {
                    return impl.player;
                } else if (this.packetListener instanceof net.minecraft.server.network.ServerCommonPacketListenerImpl impl) {
                    org.bukkit.craftbukkit.entity.CraftPlayer player = impl.getCraftPlayer();
                    return player == null ? null : player.getHandle();
                }
                return null;
            }
            // Paper end - add utility methods
            // Paper start - packet limiter
            protected final Object PACKET_LIMIT_LOCK = new Object();
            protected final @Nullable io.papermc.paper.util.IntervalledCounter allPacketCounts = io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.allPackets.isEnabled() ? new io.papermc.paper.util.IntervalledCounter(
                (long)(io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.allPackets.interval() * 1.0e9)
            ) : null;
            protected final java.util.Map<Class<? extends net.minecraft.network.protocol.Packet<?>>, io.papermc.paper.util.IntervalledCounter> packetSpecificLimits = new java.util.HashMap<>();

            private boolean stopReadingPackets;
            private void killForPacketSpam() {
                this.sendPacket(new ClientboundDisconnectPacket(io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.kickMessage)), PacketSendListener.thenRun(() -> {
                    this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.kickMessage));
                }), true);
                this.setReadOnly();
                this.stopReadingPackets = true;
            }
            // Paper end - packet limiter
            @Nullable public SocketAddress haProxyAddress; // Paper - Add API to get player's proxy address
        """);
        source.insert("head Connection/exceptionCaught(ChannelHandlerContext, Throwable)", """
                // Paper start - Handle large packets disconnecting client
                if (throwable instanceof io.netty.handler.codec.EncoderException && throwable.getCause() instanceof PacketEncoder.PacketTooLargeException packetTooLargeException) {
                    final Packet<?> packet = packetTooLargeException.getPacket();
                    if (packet.packetTooLarge(this)) {
                        ProtocolSwapHandler.handleOutboundTerminalPacket(channelhandlercontext, packet);
                        return;
                    } else if (packet.isSkippable()) {
                        Connection.LOGGER.debug("Skipping packet due to errors", throwable.getCause());
                        ProtocolSwapHandler.handleOutboundTerminalPacket(channelhandlercontext, packet);
                        return;
                    } else {
                        throwable = throwable.getCause();
                    }
                }
                // Paper end - Handle large packets disconnecting client
        """);
        source.insert("before Connection/exceptionCaught(ChannelHandlerContext, Throwable)/use TimeoutException", """
                        net.minecraft.server.level.ServerPlayer player = this.getPlayer(); // Paper - Add API for quit reason
        """);
        source.insert("before Connection/exceptionCaught(ChannelHandlerContext, Throwable)/type_cast [1/2]", """
                            if (player != null) player.quitReason = org.bukkit.event.player.PlayerQuitEvent.QuitReason.TIMED_OUT; // Paper - Add API for quit reason
        """);
        source.insert("before Connection/exceptionCaught(ChannelHandlerContext, Throwable)/use flag", """
                            if (player != null) player.quitReason = org.bukkit.event.player.PlayerQuitEvent.QuitReason.ERRONEOUS_STATE; // Paper - Add API for quit reason
        """);
        source.replace("Connection/exceptionCaught(ChannelHandlerContext, Throwable)/equal_to", """
                                boolean doesDisconnectExist = this.packetListener.protocol() != ConnectionProtocol.STATUS && this.packetListener.protocol() != ConnectionProtocol.HANDSHAKING; // Paper
                                if (this.getSending() == PacketFlow.CLIENTBOUND && doesDisconnectExist) { // Paper
        """);
        source.replace("before Connection/exceptionCaught(ChannelHandlerContext, Throwable)/use net", "tail Connection/exceptionCaught(ChannelHandlerContext, Throwable)", """
                if (net.minecraft.server.MinecraftServer.getServer().isDebugging()) io.papermc.paper.util.TraceUtil.printStackTrace(throwable); // Spigot // Paper
        """);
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
        source.insert("before Connection/channelRead0(ChannelHandlerContext, Packet<?>)/rejectedexecutionexception", """
                            } catch (io.papermc.paper.util.ServerStopRejectedExecutionException ignored) { // Paper - do not prematurely disconnect players on stop
        """);
        source.replace("head Connection/send(Packet<?>, PacketSendListener, boolean)", "after Connection/send(Packet<?>, PacketSendListener, boolean)/call flushQueue", """
                // Paper start - Optimize network: Handle oversized packets better
                final boolean connected = this.isConnected();
                if (!connected && !this.preparing) {
                    return;
                }

                packet.onPacketDispatch(this.getPlayer());
                if (connected && (InnerUtil.canSendImmediate(this, packet)
                    || (io.papermc.paper.util.MCUtil.isMainThread() && packet.isReady() && this.pendingActions.isEmpty()
                    && (packet.getExtraPackets() == null || packet.getExtraPackets().isEmpty())))) {
        """);
        source.replace("before Connection/send(Packet<?>, PacketSendListener, boolean)/call add", "after Connection/send(Packet<?>, PacketSendListener, boolean)/if", """
                    // Write the packets to the queue, then flush - antixray hooks there already
                    final java.util.List<Packet<?>> extraPackets = InnerUtil.buildExtraPackets(packet);
                    final boolean hasExtraPackets = extraPackets != null && !extraPackets.isEmpty();
                    if (!hasExtraPackets) {
                        this.pendingActions.add(new PacketSendAction(packet, callbacks, flush));
                    } else {
                        final java.util.List<PacketSendAction> actions = new java.util.ArrayList<>(1 + extraPackets.size());
                        actions.add(new PacketSendAction(packet, null, false)); // Delay the future listener until the end of the extra packets

                        for (int i = 0, len = extraPackets.size(); i < len;) {
                            final Packet<?> extraPacket = extraPackets.get(i);
                            final boolean end = ++i == len;
                            actions.add(new PacketSendAction(extraPacket, end ? callbacks : null, end)); // Append listener to the end
                        }
        """);
        source.insert("tail Connection/send(Packet<?>, PacketSendListener, boolean)", """
                        this.pendingActions.addAll(actions);
                    }

                    this.flushQueue();
                    // Paper end - Optimize network
                }
        """);
        source.replace("Connection/runOnceConnected(Consumer<Connection>)/call add", """
                    this.pendingActions.add(new WrappedConsumer(task)); // Paper - Optimize network
        """);
        source.insert("head Connection/doSendPacket(Packet<?>, PacketSendListener, boolean)", """
                // Paper start - Optimize network
                final net.minecraft.server.level.ServerPlayer player = this.getPlayer();
                if (!this.isConnected()) {
                    packet.onPacketDispatchFinish(player, null);
                    return;
                }
                try {
                // Paper end - Optimize network
        """);
        source.insert("before Connection/doSendPacket(Packet<?>, PacketSendListener, boolean)/call addListener [3/3]", """
                // Paper start - Optimize network
                if (packet.hasFinishListener()) {
                    channelfuture.addListener((ChannelFutureListener) channelFuture -> packet.onPacketDispatchFinish(player, channelFuture));
                }
        """);
        source.insert("tail Connection/doSendPacket(Packet<?>, PacketSendListener, boolean)", """
                } catch (final Exception e) {
                    LOGGER.error("NetworkException: {}", player, e);
                    this.disconnect(Component.translatable("disconnect.genericReason", "Internal Exception: " + e.getMessage()));
                    packet.onPacketDispatchFinish(player, null);
                }
                // Paper end - Optimize network
        """);
        source.replace("Connection/flushChannel()/call add", """
                    this.pendingActions.add(new WrappedConsumer(Connection::flush)); // Paper - Optimize network
        """);
        source.replace("before Connection/flushQueue()", "before Connection/flushQueue()/synchronized", """
            // Paper start - Optimize network: Rewrite this to be safer if ran off main thread
            private boolean flushQueue() {
                if (!this.isConnected()) {
                    return true;
                }
                if (io.papermc.paper.util.MCUtil.isMainThread()) {
                    return this.processQueue();
                } else if (this.isPending) {
                    // Should only happen during login/status stages
        """);
        source.replace("Connection/flushQueue()/consumer", """
                        return this.processQueue();
                    }
                }
                return false;
            }

            private boolean processQueue() {
                if (this.pendingActions.isEmpty()) {
                    return true;
                }

                // If we are on main, we are safe here in that nothing else should be processing queue off main anymore
                // But if we are not on main due to login/status, the parent is synchronized on packetQueue
                final java.util.Iterator<WrappedConsumer> iterator = this.pendingActions.iterator();
                while (iterator.hasNext()) {
                    final WrappedConsumer queued = iterator.next(); // poll -> peek
        """);
        source.replace("before Connection/flushQueue()/call poll", "after Connection/flushQueue()/call accept", """
                    // Fix NPE (Spigot bug caused by handleDisconnection())
                    if (queued == null) {
                        return true;
                    }

                    if (queued.isConsumed()) {
                        continue;
                    }

                    if (queued instanceof PacketSendAction packetSendAction) {
                        final Packet<?> packet = packetSendAction.packet;
                        if (!packet.isReady()) {
                            return false;
        """);
        source.insert("after Connection/flushQueue()/while_loop", """
                    }
        """);
        source.insert("tail Connection/flushQueue()/block [3/4]", """
                    iterator.remove();
                    if (queued.tryMarkConsumed()) {
                        queued.accept(this);
        """);
        source.insert("tail Connection/flushQueue()", """
                return true;
        """);
        source.insert("after Connection/flushQueue()", """
            // Paper end - Optimize network
        """);
        source.insert("before Connection/tick()", """
            private static final int MAX_PER_TICK = io.papermc.paper.configuration.GlobalConfiguration.get().misc.maxJoinsPerTick; // Paper - Buffer joins to world
            private static int joinAttemptsThisTick; // Paper - Buffer joins to world
            private static int currTick; // Paper - Buffer joins to world
        """);
        source.insert("before Connection/tick()/packetlistener", """
                // Paper start - Buffer joins to world
                if (Connection.currTick != net.minecraft.server.MinecraftServer.currentTick) {
                    Connection.currTick = net.minecraft.server.MinecraftServer.currentTick;
                    Connection.joinAttemptsThisTick = 0;
                }
                // Paper end - Buffer joins to world
        """);
        source.insert("before Connection/tick()/use tickablepacketlistener", """
                    // Paper start - Buffer joins to world
                    if (!(this.packetListener instanceof net.minecraft.server.network.ServerLoginPacketListenerImpl loginPacketListener)
                        || loginPacketListener.state != net.minecraft.server.network.ServerLoginPacketListenerImpl.State.VERIFYING
                        || Connection.joinAttemptsThisTick++ < MAX_PER_TICK) {
                    // Paper start - detailed watchdog information
                    net.minecraft.network.protocol.PacketUtils.packetProcessing.push(this.packetListener);
                    try {
        """);
        source.insert("after Connection/tick()/use tickablepacketlistener", """
                    } finally {
                        net.minecraft.network.protocol.PacketUtils.packetProcessing.pop();
                    } // Paper end - detailed watchdog information
                    } // Paper end - Buffer joins to world
        """);
        source.replace("Connection/tick()/call flush", """
                    if (enableExplicitFlush) this.channel.eventLoop().execute(() -> this.channel.flush()); // Paper - Disable explicit network manager flushing; we don't need to explicit flush here, but allow opt in incase issues are found to a better version
        """);
        source.insert("after Connection/disconnect(DisconnectionDetails)/boolean_literal", """
                this.clearPacketQueue(); // Paper - Optimize network
        """);
        source.replace("before Connection/setEncryptionKey(Cipher, Cipher)", "tail Connection/setEncryptionKey(Cipher, Cipher)", """
            // Paper start - Use Velocity cipher
        //    public void setEncryptionKey(Cipher decryptionCipher, Cipher encryptionCipher) {
        //        this.encrypted = true;
        //        this.channel.pipeline().addBefore("splitter", "decrypt", new CipherDecoder(decryptionCipher));
        //        this.channel.pipeline().addBefore("prepender", "encrypt", new CipherEncoder(encryptionCipher));
        //    }

            public void setupEncryption(javax.crypto.SecretKey key) throws net.minecraft.util.CryptException {
                if (!this.encrypted) {
                    try {
                        com.velocitypowered.natives.encryption.VelocityCipher decryption = com.velocitypowered.natives.util.Natives.cipher.get().forDecryption(key);
                        com.velocitypowered.natives.encryption.VelocityCipher encryption = com.velocitypowered.natives.util.Natives.cipher.get().forEncryption(key);

                        this.encrypted = true;
                        this.channel.pipeline().addBefore("splitter", "decrypt", new CipherDecoder(decryption));
                        this.channel.pipeline().addBefore("prepender", "encrypt", new CipherEncoder(encryption));
                    } catch (java.security.GeneralSecurityException e) {
                        throw new net.minecraft.util.CryptException(e);
                    }
                }
        """);
        source.insert("after Connection/setEncryptionKey(Cipher, Cipher)", """
            // Paper end - Use Velocity cipher
        """);
        source.insert("before Connection/setupCompression(int, boolean)", """
            // Paper start - add proper async disconnect
            public void enableAutoRead() {
                if (this.channel != null) {
                    this.channel.config().setAutoRead(true);
                }
            }
            // Paper end - add proper async disconnect

        """);
        source.insert("before Connection/setupCompression(int, boolean)/channelhandler", """
                    com.velocitypowered.natives.compression.VelocityCompressor compressor = com.velocitypowered.natives.util.Natives.compress.get().create(io.papermc.paper.configuration.GlobalConfiguration.get().misc.compressionLevel.or(-1)); // Paper - Use Velocity cipher
        """);
        source.replace("Connection/setupCompression(int, boolean)/use packetdecompressor", """
                        packetdecompressor.setThreshold(compressor, compressionThreshold, rejectsBadPackets); // Paper - Use Velocity cipher
        """);
        source.replace("Connection/setupCompression(int, boolean)/new CompressionDecoder", """
                        this.channel.pipeline().addAfter("splitter", "decompress", new CompressionDecoder(compressor, compressionThreshold, rejectsBadPackets)); // Paper - Use Velocity cipher
        """);
        source.replace("Connection/setupCompression(int, boolean)/new CompressionEncoder", """
                        this.channel.pipeline().addAfter("prepender", "compress", new CompressionEncoder(compressor, compressionThreshold)); // Paper - Use Velocity cipher
        """);
        source.insert("tail Connection/setupCompression(int, boolean)/block [2/9]", """
                    this.channel.pipeline().fireUserEventTriggered(io.papermc.paper.network.ConnectionEvent.COMPRESSION_THRESHOLD_SET); // Paper - Add Channel initialization listeners
        """);
        source.insert("tail Connection/setupCompression(int, boolean)/block [7/9]", """
                    this.channel.pipeline().fireUserEventTriggered(io.papermc.paper.network.ConnectionEvent.COMPRESSION_DISABLED); // Paper - Add Channel initialization listeners
        """);
        source.replace("Connection/handleDisconnection()/call warn", """
                        // Connection.LOGGER.warn("handleDisconnection() called twice"); // Paper - Don't log useless message
        """);
        source.replace("Connection/handleDisconnection()/call clear", """
                        this.clearPacketQueue(); // Paper - Optimize network
                        // Paper start - Add PlayerConnectionCloseEvent
                        final PacketListener packetListener = this.getPacketListener();
                        if (packetListener instanceof net.minecraft.server.network.ServerCommonPacketListenerImpl commonPacketListener) {
                            /* Player was logged in, either game listener or configuration listener */
                            final com.mojang.authlib.GameProfile profile = commonPacketListener.getOwner();
                            new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(profile.getId(),
                                profile.getName(), ((InetSocketAddress) this.address).getAddress(), false).callEvent();
                        } else if (packetListener instanceof net.minecraft.server.network.ServerLoginPacketListenerImpl loginListener) {
                            /* Player is login stage */
                            switch (loginListener.state) {
                                case VERIFYING:
                                case WAITING_FOR_DUPE_DISCONNECT:
                                case PROTOCOL_SWITCHING:
                                case ACCEPTED:
                                    final com.mojang.authlib.GameProfile profile = loginListener.authenticatedProfile; /* Should be non-null at this stage */
                                    new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(profile.getId(), profile.getName(),
                                        ((InetSocketAddress) this.address).getAddress(), false).callEvent();
                            }
                        }
                        // Paper end - Add PlayerConnectionCloseEvent
        """);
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
}
