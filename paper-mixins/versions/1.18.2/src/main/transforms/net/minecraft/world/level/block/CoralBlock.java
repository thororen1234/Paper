package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CoralBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CoralBlock/tick(BlockState, ServerLevel, BlockPos, Random)/call scanForWater", "before CoralBlock/tick(BlockState, ServerLevel, BlockPos, Random)/int_literal", "");
    }
}
