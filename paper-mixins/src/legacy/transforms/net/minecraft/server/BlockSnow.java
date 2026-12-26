package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSnow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.11.2 {
            "before BlockSnow/b(World, BlockPosition, IBlockData, Random)/call b",
            //?} else {
            /*"after BlockSnow/b(World, BlockPosition, IBlockData, Random)/greater_than",
            *///?}
            """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), Blocks.AIR).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
