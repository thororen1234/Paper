package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetherFungusBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NetherFungusBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState, BonemealSource)/call place", """
                this.getFeature(level)
                    // CraftBukkit start
                    .map((value) -> {
                        if (this == Blocks.WARPED_FUNGUS) {
                            SaplingBlock.treeType = org.bukkit.TreeType.WARPED_FUNGUS;
                        } else if (this == Blocks.CRIMSON_FUNGUS) {
                            SaplingBlock.treeType = org.bukkit.TreeType.CRIMSON_FUNGUS;
                        }
                        return value;
                    })
                    .ifPresent(feature -> feature.value().place(level, level.getChunkSource().getGenerator(), random, pos));
                // CraftBukkit end
        """);
    }
}
