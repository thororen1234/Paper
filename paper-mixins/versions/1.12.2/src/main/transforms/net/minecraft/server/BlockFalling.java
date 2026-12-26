package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFalling implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail BlockFalling/a(World, BlockPosition, IBlockData, IBlockData)", """
            // Paper start - OBFHELPER
            public static boolean canMoveThrough(IBlockData blockdata) {
                return BlockFalling.x(blockdata);
            }
            // Paper end

        """);
    }
}
