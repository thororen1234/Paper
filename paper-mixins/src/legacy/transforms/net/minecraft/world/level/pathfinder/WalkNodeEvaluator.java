package io.papermc.paper.transforms.net.minecraft.world.level.pathfinder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WalkNodeEvaluator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WalkNodeEvaluator/getPathTypeFromState(BlockGetter, BlockPos)", "after WalkNodeEvaluator/getPathTypeFromState(BlockGetter, BlockPos)/blockState", """
                // Paper start - Do not load chunks during pathfinding
                BlockState blockState = world.getBlockStateIfLoaded(pos);
                if (blockState == null) {
                    return PathType.BLOCKED;
                }
                // Paper end
        """);
    }
}
