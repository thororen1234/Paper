package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CoralFanBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CoralFanBlock/tick(BlockState, ServerLevel, BlockPos, Random)/call scanForWater", "before CoralFanBlock/tick(BlockState, ServerLevel, BlockPos, Random)/type_cast", "");
    }
}
