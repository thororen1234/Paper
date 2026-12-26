package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CoralPlantBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CoralPlantBlock/tick(BlockState, ServerLevel, BlockPos, Random)/call scanForWater", "before CoralPlantBlock/tick(BlockState, ServerLevel, BlockPos, Random)/type_cast", "");
    }
}
