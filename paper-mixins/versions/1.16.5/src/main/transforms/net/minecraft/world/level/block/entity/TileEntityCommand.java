package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head TileEntityCommand/anonymous", """
                // CraftBukkit start
                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandListenerWrapper wrapper) {
                    return new org.bukkit.craftbukkit.command.CraftBlockCommandSender(wrapper, TileEntityCommand.this);
                }
                // CraftBukkit end

        """);
    }
}
