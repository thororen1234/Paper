package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DirtPathBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head DirtPathBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block", """
                // CraftBukkit start - do not fade if the block is valid here
                if (state.canSurvive(level, pos)) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
