package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CoralPlantBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CoralPlantBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call scanForWater", "before CoralPlantBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/type_cast", "");
    }
}
