package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockIce implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockIce/b(World, BlockPosition, IBlockData, Random)/minus", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), world.worldProvider.n() ? Blocks.AIR : Blocks.WATER).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        \s\s\s\s\s\s\s\s\s\s\s\s
        """);
    }
}
