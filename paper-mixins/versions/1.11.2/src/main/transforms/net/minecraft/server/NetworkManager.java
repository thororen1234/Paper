package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetworkManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NetworkManager/h", "after NetworkManager/j", """
            // private final Queue<NetworkManager.QueuedPacket> i = Queues.newConcurrentLinkedQueue(); // Paper
            // private final ReentrantReadWriteLock j = new ReentrantReadWriteLock(); // Paper
        """);
        source.replace("NetworkManager/l", """
            // Spigot Start // PAIL
            public SocketAddress l;
            public java.util.UUID spoofedUUID;
            public com.mojang.authlib.properties.Property[] spoofedProfile;
            public boolean preparing = true;
            // Spigot End
        """);
        source.insert("after NetworkManager/channelActive(ChannelHandlerContext)/call remoteAddress", """
                // Spigot Start
                this.preparing = false;
                // Spigot End
        """);
        source.insert("tail NetworkManager/exceptionCaught(ChannelHandlerContext, Throwable)", """
                if (MinecraftServer.getServer().isDebugging()) throwable.printStackTrace(); // Spigot
        """);
        source.replace("NetworkManager/a(ChannelHandlerContext, Packet<?>)/call a", """
                        ((Packet) packet).a(this.m); // CraftBukkit - decompile error
        """);
        source.replace("after NetworkManager/sendPacket(Packet<?>)/call a", "after NetworkManager/sendPacket(Packet<?>)/try", "");
        source.replace("after NetworkManager/sendPacket(Packet<?>)/if", "tail NetworkManager/sendPacket(Packet<?>)", """
                // Paper start - Remove but force a conflict
        //        else {
        //            this.j.writeLock().lock();
        //
        //            try {
        //                this.i.add(new NetworkManager.QueuedPacket(packet, (GenericFutureListener[]) null));
        //            } finally {
        //                this.j.writeLock().unlock();
        //            }
        //        }
                // Paper end
        """);
        source.replace("after NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>, GenericFutureListener<? extends Future<? super Void>>[])/call a", "after NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>, GenericFutureListener<? extends Future<? super Void>>[])/try", "");
        source.replace("after NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>, GenericFutureListener<? extends Future<? super Void>>[])/if", "tail NetworkManager/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>, GenericFutureListener<? extends Future<? super Void>>[])", """
                // Paper start - Remove but force a conflict
        //        else {
        //            this.j.writeLock().lock();
        //
        //            try {
        //                this.i.add(new NetworkManager.QueuedPacket(packet, (GenericFutureListener[]) ArrayUtils.add(agenericfuturelistener, 0, genericfuturelistener)));
        //            } finally {
        //                this.j.writeLock().unlock();
        //            }
        //        }
                // Paper end
        """);
        source.replace("head NetworkManager/m()", "tail NetworkManager/m()", """
                // Paper start - Remove but force a conflict
        //        if (this.channel != null && this.channel.isOpen()) {
        //            this.j.readLock().lock();
        //
        //            try {
        //                while (!this.i.isEmpty()) {
        //                    NetworkManager.QueuedPacket networkmanager_queuedpacket = (NetworkManager.QueuedPacket) this.i.poll();
        //
        //                    this.a(networkmanager_queuedpacket.a, networkmanager_queuedpacket.b);
        //                }
        //            } finally {
        //                this.j.readLock().unlock();
        //            }
        //
        //        }
                // Paper end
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
                         // this.i.clear(); // Free up packet queue. // Paper - remove unneeded packet queue
        """);
        source.replace("before NetworkManager/channelRead0(ChannelHandlerContext, Object)", "head NetworkManager/channelRead0(ChannelHandlerContext, Object)", """
            protected void channelRead0(ChannelHandlerContext channelhandlercontext, Packet object) throws Exception { // CraftBukkit - fix decompile error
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
