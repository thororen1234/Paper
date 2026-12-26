package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetworkManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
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
        //? if >= 1.9.4 {
        source.replace("NetworkManager/a(ChannelHandlerContext, Packet<?>)/call a", """
                        ((Packet) packet).a(this.m); // CraftBukkit - decompile error
        """);
        //?}
        source.insert("head NetworkManager/close(IChatBaseComponent)", """
                // Spigot Start
                this.preparing = false;
                // Spigot End
        """);
        source.replace("after NetworkManager/close(IChatBaseComponent)/call isOpen", "after NetworkManager/close(IChatBaseComponent)/call close", """
                    this.channel.close(); // We can't wait as this may be called from an event loop.
        """);
        source.insert(
            //? if >= 1.9.4 {
            "after NetworkManager/handleDisconnection()/if [3/3]",
            //?} else {
            /*"after NetworkManager/l()/if [3/3]",
            *///?}
            """
                        this.i.clear(); // Free up packet queue.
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
