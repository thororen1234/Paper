package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartCommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MinecartCommandBlock/MinecartCommandBase/createCommandSourceStack()/int_literal", """
                        this.getLevel().paperConfig().commandBlocks.permissionsLevel, // Paper - configurable command block perm level
        """);
        source.insert("tail MinecartCommandBlock/MinecartCommandBase", """

                // CraftBukkit start
                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack wrapper) {
                    return net.minecraft.world.entity.vehicle.MinecartCommandBlock.this.getBukkitEntity();
                }
                // CraftBukkit end
        """);
    }
}
