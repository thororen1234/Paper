package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ICommandListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ICommandListener/anonymous", """

                // CraftBukkit start
                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandListenerWrapper wrapper) {
                    throw new UnsupportedOperationException("Not supported yet.");
                }
                // CraftBukkit end
        """);
        source.insert("tail ICommandListener", """

            org.bukkit.command.CommandSender getBukkitSender(CommandListenerWrapper wrapper); // CraftBukkit
        """);
    }
}
