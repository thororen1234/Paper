package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMagma implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockMagma/stepOn(World, BlockPosition, Entity)/call i", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.blockDamage = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()); // CraftBukkit
        """);
        source.insert("after BlockMagma/stepOn(World, BlockPosition, Entity)/float_literal", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.blockDamage = null; // CraftBukkit
        """);
    }
}
