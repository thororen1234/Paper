package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMagma implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.11.2 {
            "after BlockMagma/stepOn(World, BlockPosition, Entity)/call i",
            //?} else {
            /*"after BlockMagma/stepOn(World, BlockPosition, Entity)/call j",
            *///?}
            """
                    org.bukkit.craftbukkit.event.CraftEventFactory.blockDamage = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()); // CraftBukkit
        """);
        source.insert("after BlockMagma/stepOn(World, BlockPosition, Entity)/float_literal", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.blockDamage = null; // CraftBukkit
        """);
    }
}
