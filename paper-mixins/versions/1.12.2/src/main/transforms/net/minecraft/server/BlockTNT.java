package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTNT implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockTNT/a(World, BlockPosition, IBlockData, Entity)/call a", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityarrow, blockposition, Blocks.AIR, 0).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
    }
}
