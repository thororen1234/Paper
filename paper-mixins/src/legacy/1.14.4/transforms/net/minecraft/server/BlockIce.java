package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockIce implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.14.4 {
            "head BlockIce/melt(IBlockData, World, BlockPosition)",
            //?} else {
            /*"head BlockIce/b(IBlockData, World, BlockPosition)",
            *///?}
            """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, blockposition, world.worldProvider.isNether() ? Blocks.AIR.getBlockData() : Blocks.WATER.getBlockData()).isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
