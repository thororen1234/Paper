package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetworkManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.14.4 {
        source.replace("after NetworkManager/h", "before NetworkManager/channel", """
            private final Queue<NetworkManager.QueuedPacket> packetQueue = Queues.newConcurrentLinkedQueue(); private final Queue<NetworkManager.QueuedPacket> getPacketQueue() { return this.packetQueue; } // Paper - OBFHELPER
        """);
        //?} else {
        /*source.insert("before access net", """

        """);
        source.replace("after NetworkManager/h", "before NetworkManager/j", """
            private final Queue<NetworkManager.QueuedPacket> packetQueue = Queues.newConcurrentLinkedQueue();  private final Queue<NetworkManager.QueuedPacket> getPacketQueue() { return this.packetQueue; } // Paper - OBFHELPER
        """);
        *///?}
        source.replace("after NetworkManager/channel", "after NetworkManager/socketAddress", """
            public SocketAddress socketAddress; public void setSpoofedRemoteAddress(SocketAddress address) { this.socketAddress = address; } // Paper - OBFHELPER
            // Spigot Start
            public java.util.UUID spoofedUUID;
            public com.mojang.authlib.properties.Property[] spoofedProfile;
            public boolean preparing = true;
            // Spigot End
        """);
        source.insert(
            //? if >= 1.14.4 {
            "after NetworkManager/u",
            //?} else {
            /*"after NetworkManager/v",
            *///?}
            """
            // Paper start - NetworkClient implementation
            public int protocolVersion;
            public java.net.InetSocketAddress virtualHost;
            private static boolean enableExplicitFlush = Boolean.getBoolean("paper.explicit-flush");
            // Paper end
        """);
        source.insert("after NetworkManager/channelActive(ChannelHandlerContext)/call remoteAddress", """
                // Spigot Start
                this.preparing = false;
                // Spigot End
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
        source.replace("head NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)", "after NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/call o", """
                if (this.isConnected() && this.sendPacketQueue() && !(packet instanceof PacketPlayOutMapChunk && !((PacketPlayOutMapChunk) packet).isReady())) { // Paper - Async-Anti-Xray - Add chunk packets which are not ready or all packets if the packet queue contains chunk packets which are not ready to the packet queue and send the packets later in the right order
                    //this.o(); // Paper - Async-Anti-Xray - Move to if statement (this.sendPacketQueue())
        """);
        source.insert("before NetworkManager/b(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)", """
            private void dispatchPacket(Packet<?> packet, @Nullable GenericFutureListener<? extends Future<? super Void>> genericFutureListener) { this.b(packet, genericFutureListener); } // Paper - OBFHELPER
        """);
        source.insert("tail NetworkManager/b(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)", """
                // Paper start
                java.util.List<Packet> extraPackets = packet.getExtraPackets();
                if (extraPackets != null && !extraPackets.isEmpty()) {
                    for (Packet extraPacket : extraPackets) {
                        this.dispatchPacket(extraPacket, genericfuturelistener);
                    }
                }
                // Paper end

        """);
        source.replace("before NetworkManager/o()", "head NetworkManager/o()", """
            // Paper start - Async-Anti-Xray - Stop dispatching further packets and return false if the peeked packet is a chunk packet which is not ready
            private boolean sendPacketQueue() { return this.o(); } // OBFHELPER // void -> boolean
            private boolean o() { // void -> boolean
        """);
        //? if >= 1.14.4 {
        source.replace("NetworkManager/o()/networkmanager_queuedpacket", """
                        while (!this.packetQueue.isEmpty()) {
                            NetworkManager.QueuedPacket networkmanager_queuedpacket = (NetworkManager.QueuedPacket) this.getPacketQueue().peek(); // poll -> peek
        """);
        source.replace("before NetworkManager/o()/type_cast", "after NetworkManager/o()/call b",
        //?} else {
        /*source.replace("NetworkManager/o()/call lock", """
                    if (this.packetQueue.isEmpty()) { // return if the packet queue is empty so that the write lock by Anti-Xray doesn't affect the vanilla performance at all
                        return true;
                    }

                    this.j.writeLock().lock(); // readLock -> writeLock (because of race condition between peek and poll)
        """);
        source.replace("NetworkManager/o()/type_cast", """
                            NetworkManager.QueuedPacket networkmanager_queuedpacket = (NetworkManager.QueuedPacket) this.getPacketQueue().peek(); // poll -> peek
        """);
        source.replace("NetworkManager/o()/call b",
        *///?}
            """
                            if (networkmanager_queuedpacket != null) { // Fix NPE (Spigot bug caused by handleDisconnection())
                                if (networkmanager_queuedpacket.getPacket() instanceof PacketPlayOutMapChunk && !((PacketPlayOutMapChunk) networkmanager_queuedpacket.getPacket()).isReady()) { // Check if the peeked packet is a chunk packet which is not ready
                                    return false; // Return false if the peeked packet is a chunk packet which is not ready
                                } else {
                                    this.getPacketQueue().poll(); // poll here
                                    this.dispatchPacket(networkmanager_queuedpacket.getPacket(), networkmanager_queuedpacket.getGenericFutureListener()); // dispatch the packet
                                }
                            }
        """);
        //? if < 1.14.4 {
        /*source.replace("NetworkManager/o()/call unlock", """
                        this.j.writeLock().unlock(); // readLock -> writeLock (because of race condition between peek and poll)
        """);
        *///?}
        source.insert("tail NetworkManager/o()", """

                return true; // Return true if all packets were dispatched
        """);
        source.insert("after NetworkManager/o()", """
            // Paper end
        """);
        source.replace("NetworkManager/a()/call flush", """
                    if (enableExplicitFlush) this.channel.eventLoop().execute(() -> this.channel.flush()); // Paper - we don't need to explicit flush here, but allow opt in incase issues are found to a better version
        """);
        source.insert("head NetworkManager/close(IChatBaseComponent)", """
                // Spigot Start
                this.preparing = false;
                // Spigot End
        """);
        source.replace("after NetworkManager/close(IChatBaseComponent)/call isOpen", "after NetworkManager/close(IChatBaseComponent)/call close", """
                    this.channel.close(); // We can't wait as this may be called from an event loop.
        """);
        source.insert("after NetworkManager/handleDisconnection()/if [3/3]", """
                        this.packetQueue.clear(); // Free up packet queue.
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
