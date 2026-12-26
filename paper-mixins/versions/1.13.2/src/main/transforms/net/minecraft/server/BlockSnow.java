package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSnow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockSnow/a(IBlockData, World, BlockPosition, Random)/call a", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
