package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FungusBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head FungusBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState)/block", "tail FungusBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState)", """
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
                    .ifPresent(holder -> holder.value().place(level, level.getChunkSource().getGenerator(), random, pos));
                // CraftBukkit end
        """);
    }
}
