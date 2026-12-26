package io.papermc.paper.transforms.net.minecraft.world.level.pathfinder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WalkNodeEvaluator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WalkNodeEvaluator/checkNeighbourBlocks(BlockGetter, BlockPos.MutableBlockPos, BlockPathTypes)/plus", "after WalkNodeEvaluator/checkNeighbourBlocks(BlockGetter, BlockPos.MutableBlockPos, BlockPathTypes)/blockState", """
                                // Paper start - Do not load chunks during pathfinding
                                BlockState blockState = world.getBlockStateIfLoaded(pos);
                                if (blockState == null) {
                                    return BlockPathTypes.BLOCKED;
                                } else {
                                // Paper end - Do not load chunks during pathfinding
        """);
        source.replace("WalkNodeEvaluator/checkNeighbourBlocks(BlockGetter, BlockPos.MutableBlockPos, BlockPathTypes)/call getFluidState", """
                                if (blockState.getFluidState().is(FluidTags.WATER)) { // Paper - Perf: Reduce blockpos allocation from pathfinding
        """);
        source.insert("after WalkNodeEvaluator/checkNeighbourBlocks(BlockGetter, BlockPos.MutableBlockPos, BlockPathTypes)/if [5/5]", """
                                } // Paper
        """);
        source.replace("head WalkNodeEvaluator/getBlockPathTypeRaw(BlockGetter, BlockPos)", "after WalkNodeEvaluator/getBlockPathTypeRaw(BlockGetter, BlockPos)/blockState", """
                BlockState blockState = world.getBlockStateIfLoaded(pos); // Paper - Do not load chunks during pathfinding
                if (blockState == null) return BlockPathTypes.BLOCKED; // Paper - Do not load chunks during pathfinding
        """);
        source.replace("WalkNodeEvaluator/getBlockPathTypeRaw(BlockGetter, BlockPos)/fluidState", """
                    FluidState fluidState = blockState.getFluidState(); // Paper - Perf: Reduce blockpos allocation from pathfinding
        """);
    }
}
