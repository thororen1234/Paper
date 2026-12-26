package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetworkManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NetworkManager/h", "after NetworkManager/i", """
            private final Queue<NetworkManager.QueuedPacket> i = Queues.newConcurrentLinkedQueue(); private final Queue<NetworkManager.QueuedPacket> getPacketQueue() { return this.i; } // Paper - Anti-Xray - OBFHELPER
        """);
        source.replace("NetworkManager/l", """
            // Spigot Start // PAIL
            public SocketAddress l;
            public java.util.UUID spoofedUUID;
            public com.mojang.authlib.properties.Property[] spoofedProfile;
            public boolean preparing = true;
            // Spigot End
        """);
        source.insert("after NetworkManager/p", """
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
        source.replace("NetworkManager/a(ChannelHandlerContext, Packet<?>)/call a", """
                        ((Packet) packet).a(this.m); // CraftBukkit - decompile error
        """);
        source.replace("head NetworkManager/sendPacket(Packet<?>)", "after NetworkManager/sendPacket(Packet<?>)/call m", """
                if (this.isConnected() && this.trySendQueue() && !(packet instanceof PacketPlayOutMapChunk && !((PacketPlayOutMapChunk) packet).isReady())) { // Paper - Async-Anti-Xray - Add chunk packets which are not ready or all packets if the queue contains chunk packets which are not ready to the queue and send the packets later in the right order
                    //this.m(); // Paper - Async-Anti-Xray - Move to if statement (this.trySendQueue())
        """);
        source.replace("head NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>, GenericFutureListener<? extends Future<? super Void>>[])", "after NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>, GenericFutureListener<? extends Future<? super Void>>[])/call m", """
                if (this.isConnected() && this.trySendQueue() && !(packet instanceof PacketPlayOutMapChunk && !((PacketPlayOutMapChunk) packet).isReady())) { // Paper - Async-Anti-Xray - Add chunk packets which are not ready or all packets if the queue contains chunk packets which are not ready to the queue and send the packets later in the right order
                    //this.m(); // Paper - Async-Anti-Xray - Move to if statement (this.trySendQueue())
        """);
        source.insert("before NetworkManager/a(Packet<?>, GenericFutureListener<? extends Future<? super Void>>[])", """
            private void dispatchPacket(final Packet<?> packet, @Nullable final GenericFutureListener<? extends Future<? super Void>>[] genericFutureListeners) { this.a(packet, genericFutureListeners); } // Paper - Anti-Xray - OBFHELPER
        """);
        source.insert("tail NetworkManager/a(Packet<?>, GenericFutureListener<? extends Future<? super Void>>[])", """
                // Paper start
                java.util.List<Packet> extraPackets = packet.getExtraPackets();
                if (extraPackets != null && !extraPackets.isEmpty()) {
                    for (Packet extraPacket : extraPackets) {
                        this.dispatchPacket(extraPacket, agenericfuturelistener);
                    }
                }
                // Paper end

        """);
        source.replace("before NetworkManager/m()", "head NetworkManager/m()", """
            // Paper start - Async-Anti-Xray - Stop dispatching further packets and return false if the peeked packet is a chunk packet which is not ready
            private boolean trySendQueue() { return this.m(); } // OBFHELPER
            private boolean m() { // void -> boolean
        """);
        source.replace("NetworkManager/m()/call lock", """
                    if (this.i.isEmpty()) { // return if the packet queue is empty so that the write lock by Anti-Xray doesn't affect the vanilla performance at all
                        return true;
                    }

                    this.j.writeLock().lock(); // readLock -> writeLock (because of race condition between peek and poll)
        """);
        source.replace("NetworkManager/m()/type_cast", """
                            NetworkManager.QueuedPacket networkmanager_queuedpacket = (NetworkManager.QueuedPacket) this.getPacketQueue().peek(); // poll -> peek
        """);
        source.replace("NetworkManager/m()/call a", """
                            if (networkmanager_queuedpacket != null) { // Fix NPE (Spigot bug caused by handleDisconnection())
                                if (networkmanager_queuedpacket.getPacket() instanceof PacketPlayOutMapChunk && !((PacketPlayOutMapChunk) networkmanager_queuedpacket.getPacket()).isReady()) { // Check if the peeked packet is a chunk packet which is not ready
                                    return false; // Return false if the peeked packet is a chunk packet which is not ready
                                } else {
                                    this.getPacketQueue().poll(); // poll here
                                    this.dispatchPacket(networkmanager_queuedpacket.getPacket(), networkmanager_queuedpacket.getGenericFutureListeners()); // dispatch the packet
                                }
                            }
        """);
        source.replace("NetworkManager/m()/call unlock", """
                        this.j.writeLock().unlock(); // readLock -> writeLock (because of race condition between peek and poll)
        """);
        source.insert("tail NetworkManager/m()", """

                return true; // Return true if all packets were dispatched
        """);
        source.insert("after NetworkManager/m()", """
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
                        this.i.clear(); // Free up packet queue.
        """);
        source.replace("before NetworkManager/channelRead0(ChannelHandlerContext, Object)", "head NetworkManager/channelRead0(ChannelHandlerContext, Object)", """
            protected void channelRead0(ChannelHandlerContext channelhandlercontext, Packet object) throws Exception { // CraftBukkit - fix decompile error
        """);
        source.replace("before NetworkManager/QueuedPacket/a", "after NetworkManager/QueuedPacket/b", """
                private final Packet<?> a; private final Packet<?> getPacket() { return this.a; } // Paper - Anti-Xray - OBFHELPER
                private final GenericFutureListener<? extends Future<? super Void>>[] b; private final GenericFutureListener<? extends Future<? super Void>>[] getGenericFutureListeners() { return this.b; } // Paper - Anti-Xray - OBFHELPER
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
