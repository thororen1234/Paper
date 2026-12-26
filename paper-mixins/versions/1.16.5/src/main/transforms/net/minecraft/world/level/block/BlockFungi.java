package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFungi implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BlockFungi/a(WorldServer, Random, BlockPosition, IBlockData)/block", """
                // CraftBukkit start
                if (this == Blocks.WARPED_FUNGUS) {
                    BlockSapling.treeType = org.bukkit.TreeType.WARPED_FUNGUS;
                } else if (this == Blocks.CRIMSON_FUNGUS) {
                    BlockSapling.treeType = org.bukkit.TreeType.CRIMSON_FUNGUS;
                }
                // CraftBukkit end
        """);
    }
}
