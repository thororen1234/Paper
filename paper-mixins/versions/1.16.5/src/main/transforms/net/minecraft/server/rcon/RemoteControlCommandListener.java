package io.papermc.paper.transforms.net.minecraft.server.rcon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoteControlCommandListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RemoteControlCommandListener/sendMessage(IChatBaseComponent, UUID)", """
            // CraftBukkit start - Send a String
            public void sendMessage(String message) {
                this.buffer.append(message);
            }

            @Override
            public org.bukkit.command.CommandSender getBukkitSender(CommandListenerWrapper wrapper) {
                return server.remoteConsole;
            }
            // CraftBukkit end

        """);
    }
}
