package io.papermc.paper.transforms.net.minecraft.server.rcon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RconConsoleSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after RconConsoleSource/server", """
            // CraftBukkit start
            public final java.net.SocketAddress socketAddress;
            private final org.bukkit.craftbukkit.command.CraftRemoteConsoleCommandSender remoteConsole = new org.bukkit.craftbukkit.command.CraftRemoteConsoleCommandSender(this);
        """);
        source.replace("before RconConsoleSource/<init>(MinecraftServer)", "after RconConsoleSource/<init>(MinecraftServer)/server", """
            public RconConsoleSource(MinecraftServer server, java.net.SocketAddress socketAddress) {
                this.socketAddress = socketAddress;
                // CraftBukkit end
        """);
        source.insert("before RconConsoleSource/sendSystemMessage(Component)", """
            // CraftBukkit start - Send a String
            public void sendMessage(String message) {
                this.buffer.append(message);
            }

            @Override
            public org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack wrapper) {
                return this.remoteConsole;
            }
            // CraftBukkit end

        """);
    }
}
