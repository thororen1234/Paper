package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CoralWallFanBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CoralWallFanBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call scanForWater", "before CoralWallFanBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/type_cast", "");
    }
}
