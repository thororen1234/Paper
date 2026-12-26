package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ICommandListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ICommandListener", """

            org.bukkit.command.CommandSender getBukkitSender(CommandListenerWrapper wrapper); // CraftBukkit
        """);
    }
}
