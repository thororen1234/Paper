package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetworkManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NetworkManager/channel", "after NetworkManager/socketAddress", """
            public SocketAddress socketAddress; public void setSpoofedRemoteAddress(SocketAddress address) { this.socketAddress = address; } // Paper - OBFHELPER
            // Spigot Start
            public java.util.UUID spoofedUUID;
            public com.mojang.authlib.properties.Property[] spoofedProfile;
            public boolean preparing = true;
            // Spigot End
        """);
        source.insert("after NetworkManager/u", """
            // Paper start - NetworkClient implementation
            public int protocolVersion;
            public java.net.InetSocketAddress virtualHost;
            private static boolean enableExplicitFlush = Boolean.getBoolean("paper.explicit-flush");
            // Optimize network
            boolean isPending = true;
            boolean queueImmunity = false;
            EnumProtocol protocol;
            // Paper end
        """);
        source.insert("after NetworkManager/channelActive(ChannelHandlerContext)/call remoteAddress", """
                // Spigot Start
                this.preparing = false;
                // Spigot End
        """);
        source.insert("head NetworkManager/setProtocol(EnumProtocol)", """
                protocol = enumprotocol; // Paper
        """);
        source.insert("head NetworkManager/exceptionCaught(ChannelHandlerContext, Throwable)", """
                // Paper start
                if (throwable instanceof io.netty.handler.codec.EncoderException && throwable.getCause() instanceof PacketEncoder.PacketTooLargeException) {
                    if (((PacketEncoder.PacketTooLargeException) throwable.getCause()).getPacket().packetTooLarge(this)) {
                        return;
                    } else {
                        throwable = throwable.getCause();
                    }
                }
                // Paper end
        """);
        source.insert("tail NetworkManager/exceptionCaught(ChannelHandlerContext, Throwable)", """
                if (MinecraftServer.getServer().isDebugging()) throwable.printStackTrace(); // Spigot
        """);
        source.replace("head NetworkManager/a(Packet<T>, PacketListener)", "tail NetworkManager/a(Packet<T>, PacketListener)", """
                packet.a((T) packetlistener); // CraftBukkit - decompile error
        """);
        source.insert("after NetworkManager/setPacketListener(PacketListener)", """
            // Paper start
            EntityPlayer getPlayer() {
                if (packetListener instanceof PlayerConnection) {
                    return ((PlayerConnection) packetListener).player;
                } else {
                    return null;
                }
            }
            private static class InnerUtil { // Attempt to hide these methods from ProtocolLib so it doesn't accidently pick them up.
                private static java.util.List<Packet> buildExtraPackets(Packet packet) {
                    java.util.List<Packet> extra = packet.getExtraPackets();
                    if (extra == null || extra.isEmpty()) {
                        return null;
                    }
                    java.util.List<Packet> ret = new java.util.ArrayList<>(1 + extra.size());
                    buildExtraPackets0(extra, ret);
                    return ret;
                }

                private static void buildExtraPackets0(java.util.List<Packet> extraPackets, java.util.List<Packet> into) {
                    for (Packet extra : extraPackets) {
                        into.add(extra);
                        java.util.List<Packet> extraExtra = extra.getExtraPackets();
                        if (extraExtra != null && !extraExtra.isEmpty()) {
                            buildExtraPackets0(extraExtra, into);
                        }
                    }
                }
                // Paper start
                private static boolean canSendImmediate(NetworkManager networkManager, Packet<?> packet) {
                    return networkManager.isPending || networkManager.protocol != EnumProtocol.PLAY || networkManager.queueImmunity ||
                        packet instanceof PacketPlayOutKeepAlive ||
                        packet instanceof PacketPlayOutChat ||
                        packet instanceof PacketPlayOutTabComplete;
                }
                // Paper end
            }
            // Paper end
        """);
        source.replace("head NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)", "after NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/call b", """
                // Paper start - handle oversized packets better
                boolean connected = this.isConnected();
                if (!connected && !preparing) {
                    return; // Do nothing
                }
                packet.onPacketDispatch(getPlayer());
                if (connected && (InnerUtil.canSendImmediate(this, packet) || (
                    MCUtil.isMainThread() && packet.isReady() && this.packetQueue.isEmpty() &&
                    (packet.getExtraPackets() == null || packet.getExtraPackets().isEmpty())
                ))) {
                    this.dispatchPacket(packet, genericfuturelistener);
                    return;
                }
                // write the packets to the queue, then flush - antixray hooks there already
                java.util.List<Packet> extraPackets = InnerUtil.buildExtraPackets(packet);
                boolean hasExtraPackets = extraPackets != null && !extraPackets.isEmpty();
                if (!hasExtraPackets) {
                    this.packetQueue.add(new NetworkManager.QueuedPacket(packet, genericfuturelistener));
        """);
        source.replace("NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/call add", """
                    java.util.List<NetworkManager.QueuedPacket> packets = new java.util.ArrayList<>(1 + extraPackets.size());
                    packets.add(new NetworkManager.QueuedPacket(packet, null)); // delay the future listener until the end of the extra packets

                    for (int i = 0, len = extraPackets.size(); i < len;) {
                        Packet extra = extraPackets.get(i);
                        boolean end = ++i == len;
                        packets.add(new NetworkManager.QueuedPacket(extra, end ? genericfuturelistener : null)); // append listener to the end
                    }

                    this.packetQueue.addAll(packets); // atomic
        """);
        source.replace("after NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/if", "tail NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)", """
                this.sendPacketQueue();
                // Paper end
        """);
        source.insert("before NetworkManager/b(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)", """
            private void dispatchPacket(Packet<?> packet, @Nullable GenericFutureListener<? extends Future<? super Void>> genericFutureListener) { this.b(packet, genericFutureListener); } // Paper - OBFHELPER
        """);
        source.insert("before NetworkManager/b(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/call inEventLoop", """
                EntityPlayer player = getPlayer(); // Paper
        """);
        source.insert("after NetworkManager/b(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/if [3/6]", """
                    // Paper start
                    if (!isConnected()) {
                        packet.onPacketDispatchFinish(player, null);
                        return;
                    }
                    try {
                        // Paper end
        """);
        source.insert("after NetworkManager/b(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/if [4/6]", """
                    // Paper start
                    if (packet.hasFinishListener()) {
                        channelfuture.addListener((ChannelFutureListener) channelFuture -> packet.onPacketDispatchFinish(player, channelFuture));
                    }
                    // Paper end
        """);
        source.insert("tail NetworkManager/b(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/block [3/9]", """
                    // Paper start
                    } catch (Exception e) {
                        LOGGER.error("NetworkException: " + player, e);
                        close(new ChatMessage("disconnect.genericReason", "Internal Exception: " + e.getMessage()));;
                        packet.onPacketDispatchFinish(player, null);
                    }
                    // Paper end
        """);
        source.insert("before NetworkManager/b(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/channelfuture1", """
                        // Paper start
                        if (!isConnected()) {
                            packet.onPacketDispatchFinish(player, null);
                            return;
                        }
                        try {
                            // Paper end
        """);
        source.insert("after NetworkManager/b(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/channelfuture1", """

        """);
        source.insert("after NetworkManager/b(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/if [6/6]", """
                        // Paper start
                        if (packet.hasFinishListener()) {
                            channelfuture1.addListener((ChannelFutureListener) channelFuture -> packet.onPacketDispatchFinish(player, channelFuture));
                        }
                        // Paper end
        """);
        source.insert("tail NetworkManager/b(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/block [7/9]", """
                        // Paper start
                        } catch (Exception e) {
                            LOGGER.error("NetworkException: " + player, e);
                            close(new ChatMessage("disconnect.genericReason", "Internal Exception: " + e.getMessage()));;
                            packet.onPacketDispatchFinish(player, null);
                        }
                        // Paper end
        """);
        source.replace("before NetworkManager/o()", "before NetworkManager/o()/synchronized", """
            // Paper start - rewrite this to be safer on
            private boolean sendPacketQueue() { return this.o(); } // OBFHELPER // void -> boolean
            private boolean o() { // void -> boolean
                if (!isConnected()) {
                    return true;
                }
                if (MCUtil.isMainThread()) {
                    return processQueue();
                } else if (isPending) {
                    // Should only happen during login/status stages
        """);
        source.replace("before NetworkManager/o()/networkmanager_queuedpacket", "tail NetworkManager/o()/block [3/4]", """
                        return this.processQueue();
        """);
        source.insert("tail NetworkManager/o()", """
                return false;
        """);
        source.insert("after NetworkManager/o()", """
            private boolean processQueue() {
                if (this.packetQueue.isEmpty()) return true;
                // If we are on main, we are safe here in that nothing else should be processing queue off main anymore
                // But if we are not on main due to login/status, the parent is synchronized on packetQueue
                java.util.Iterator<QueuedPacket> iterator = this.packetQueue.iterator();
                while (iterator.hasNext()) {
                    NetworkManager.QueuedPacket queued = iterator.next(); // poll -> peek
        """);
        source.insert("before NetworkManager/a()", """
                    // Fix NPE (Spigot bug caused by handleDisconnection())
                    if (queued == null) {
                        return true;
                    }

                    Packet<?> packet = queued.getPacket();
                    if (!packet.isReady()) {
                        return false;
                    } else {
                        iterator.remove();
                        this.dispatchPacket(packet, queued.getGenericFutureListener());
                    }
                }
                return true;
            }
            // Paper end

            private static final int MAX_PER_TICK = com.destroystokyo.paper.PaperConfig.maxJoinsPerTick; // Paper
            private static int joinAttemptsThisTick; // Paper
            private static int currTick; // Paper
        """);
        source.insert("after NetworkManager/a()/call o", """
                // Paper start
                if (currTick != MinecraftServer.currentTick) {
                    currTick = MinecraftServer.currentTick;
                    joinAttemptsThisTick = 0;
                }
                // Paper end
        """);
        source.insert("head NetworkManager/a()/block [2/5]", """
                    if ( ((LoginListener) this.packetListener).getLoginState() != LoginListener.EnumProtocolState.READY_TO_ACCEPT // Paper
                             || (joinAttemptsThisTick++ < MAX_PER_TICK)) { // Paper - limit the number of joins which can be processed each tick
        """);
        source.insert("tail NetworkManager/a()/block [2/5]", """
                    } // Paper
        """);
        source.replace("NetworkManager/a()/call flush", """
                    if (enableExplicitFlush) this.channel.eventLoop().execute(() -> this.channel.flush()); // Paper - we don't need to explicit flush here, but allow opt in incase issues are found to a better version
        """);
        source.insert("before NetworkManager/close(IChatBaseComponent)", """
            // Paper start
            public void clearPacketQueue() {
                EntityPlayer player = getPlayer();
                packetQueue.forEach(queuedPacket -> {
                    Packet<?> packet = queuedPacket.getPacket();
                    if (packet.hasFinishListener()) {
                        packet.onPacketDispatchFinish(player, null);
                    }
                });
                packetQueue.clear();
            } // Paper end
        """);
        source.insert("head NetworkManager/close(IChatBaseComponent)", """
                // Spigot Start
                this.preparing = false;
                clearPacketQueue(); // Paper
                // Spigot End
        """);
        source.replace("after NetworkManager/close(IChatBaseComponent)/call isOpen", "after NetworkManager/close(IChatBaseComponent)/call close", """
                    this.channel.close(); // We can't wait as this may be called from an event loop.
        """);
        source.replace("NetworkManager/handleDisconnection()/call warn", """
                        //NetworkManager.LOGGER.warn("handleDisconnection() called twice"); // Paper - Do not log useless message
        """);
        source.insert("after NetworkManager/handleDisconnection()/if [3/3]", """
                        clearPacketQueue(); // Paper
                        // Paper start - Add PlayerConnectionCloseEvent
                        final PacketListener packetListener = this.i();
                        if (packetListener instanceof PlayerConnection) {
                            /* Player was logged in */
                            final PlayerConnection playerConnection = (PlayerConnection) packetListener;
                            new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(playerConnection.player.uniqueID,
                                playerConnection.player.getName(), ((java.net.InetSocketAddress)socketAddress).getAddress(), false).callEvent();
                        } else if (packetListener instanceof LoginListener) {
                            /* Player is login stage */
                            final LoginListener loginListener = (LoginListener) packetListener;
                            switch (loginListener.getLoginState()) {
                                case READY_TO_ACCEPT:
                                case DELAY_ACCEPT:
                                case ACCEPTED:
                                    final com.mojang.authlib.GameProfile profile = loginListener.getGameProfile(); /* Should be non-null at this stage */
                                    new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(profile.getId(), profile.getName(),
                                        ((java.net.InetSocketAddress)socketAddress).getAddress(), false).callEvent();
                            }
                        }
                        // Paper end
        """);
        source.replace("NetworkManager/QueuedPacket/a", """
                private final Packet<?> a; private final Packet<?> getPacket() { return this.a; } // Paper - OBFHELPER
        """);
        source.replace("after NetworkManager/QueuedPacket/annotation", "after NetworkManager/QueuedPacket/b", """
                private final GenericFutureListener<? extends Future<? super Void>> b; private final GenericFutureListener<? extends Future<? super Void>> getGenericFutureListener() { return this.b; } // Paper - OBFHELPER
        """);
        source.insert("tail NetworkManager", """

            // Spigot Start
            public SocketAddress getRawAddress()
            {
                return this.channel.remoteAddress();
            }
            // Spigot End
        """);
    }
}
