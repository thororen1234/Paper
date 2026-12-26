package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CommandSource/anonymous/shouldInformAdmins()", """

                // CraftBukkit start
                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack stack) {
                    return io.papermc.paper.brigadier.NullCommandSender.INSTANCE; // Paper - expose a no-op CommandSender
                }
                // CraftBukkit end
        """);
        source.insert("after CommandSource/alwaysAccepts()", """

            org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack wrapper); // CraftBukkit
        """);
    }
}
