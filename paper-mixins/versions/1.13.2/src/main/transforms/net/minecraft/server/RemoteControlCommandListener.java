package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoteControlCommandListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RemoteControlCommandListener/sendMessage(IChatBaseComponent)", """
            // CraftBukkit start - Send a String
            public void sendMessage(String message) {
                this.a.append(message);
            }

            @Override
            public org.bukkit.command.CommandSender getBukkitSender(CommandListenerWrapper wrapper) {
                return b.remoteConsole;
            }
            // CraftBukkit end

        """);
    }
}
