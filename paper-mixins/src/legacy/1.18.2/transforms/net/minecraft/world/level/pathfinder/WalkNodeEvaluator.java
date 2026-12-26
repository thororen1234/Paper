package io.papermc.paper.transforms.net.minecraft.world.level.pathfinder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WalkNodeEvaluator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WalkNodeEvaluator/checkNeighbourBlocks(BlockGetter, BlockPos.MutableBlockPos, BlockPathTypes)/plus", "after WalkNodeEvaluator/checkNeighbourBlocks(BlockGetter, BlockPos.MutableBlockPos, BlockPathTypes)/blockState", """
                                // Paper start
                                BlockState blockState = world.getBlockStateIfLoaded(pos);
                                if (blockState == null) {
                                    return BlockPathTypes.BLOCKED;
                                } else {
                                // Paper end
        """);
        source.replace("WalkNodeEvaluator/checkNeighbourBlocks(BlockGetter, BlockPos.MutableBlockPos, BlockPathTypes)/call getFluidState", """
                                if (blockState.getFluidState().is(FluidTags.WATER)) {
        """);
        source.insert(
            //? if >= 1.19.4 {
            "after WalkNodeEvaluator/checkNeighbourBlocks(BlockGetter, BlockPos.MutableBlockPos, BlockPathTypes)/if [4/4]",
            //?} else {
            /*"after WalkNodeEvaluator/checkNeighbourBlocks(BlockGetter, BlockPos.MutableBlockPos, BlockPathTypes)/if [5/5]",
            *///?}
            """
                                } // Paper
        """);
        source.replace("head WalkNodeEvaluator/getBlockPathTypeRaw(BlockGetter, BlockPos)", "after WalkNodeEvaluator/getBlockPathTypeRaw(BlockGetter, BlockPos)/blockState", """
                BlockState blockState = world.getBlockStateIfLoaded(pos); // Paper
                if (blockState == null) return BlockPathTypes.BLOCKED; // Paper
        """);
        source.replace("WalkNodeEvaluator/getBlockPathTypeRaw(BlockGetter, BlockPos)/fluidState", """
                        FluidState fluidState = blockState.getFluidState(); // Paper - remove another get type call
        """);
    }
}
