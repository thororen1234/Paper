package io.papermc.paper.transforms.net.minecraft.world.level.pathfinder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WalkNodeEvaluator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WalkNodeEvaluator/getPathTypeFromState(BlockGetter, BlockPos)/call getBlockState", """
                // Paper start - Do not load chunks during pathfinding
                BlockState blockState = level.getBlockStateIfLoaded(pos);
                if (blockState == null) {
                    return PathType.BLOCKED;
                }
                // Paper end
        """);
    }
}
