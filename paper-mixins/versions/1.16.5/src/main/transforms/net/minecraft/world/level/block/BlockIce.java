package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockIce implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BlockIce/melt(IBlockData, World, BlockPosition)", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, blockposition, world.getDimensionManager().isNether() ? Blocks.AIR.getBlockData() : Blocks.WATER.getBlockData()).isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
