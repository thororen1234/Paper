package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head CommandBlockEntity/anonymous", """
                // CraftBukkit start
                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack wrapper) {
                    return new org.bukkit.craftbukkit.command.CraftBlockCommandSender(wrapper, CommandBlockEntity.this);
                }
                // CraftBukkit end

        """);
        source.replace("CommandBlockEntity/anonymous/createCommandSourceStack()/int_literal", """
                        this.getLevel().paperConfig().commandBlocks.permissionsLevel, // Paper - configurable command block perm level
        """);
    }
}
