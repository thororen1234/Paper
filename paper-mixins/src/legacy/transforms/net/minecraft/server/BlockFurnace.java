package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFurnace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockFurnace/onPlace(World, BlockPosition, IBlockData)", """
            // Paper start - Removed override of onPlace that was reversing placement direction when
            // adjacent to another block, which was not consistent with single player block placement
            /*
        """);
        source.insert("after BlockFurnace/e(World, BlockPosition, IBlockData)", """
            */
            // Paper end
        """);
    }
}
