package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DoubleBlockCombiner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DoubleBlockCombiner/combineWithNeigbour(BlockEntityType<S>, Function<BlockState, DoubleBlockCombiner.BlockType>, Function<BlockState, Direction>, DirectionProperty, BlockState, LevelAccessor, BlockPos, BiPredicate<LevelAccessor, BlockPos>)/blockPos", "before DoubleBlockCombiner/combineWithNeigbour(BlockEntityType<S>, Function<BlockState, DoubleBlockCombiner.BlockType>, Function<BlockState, Direction>, DirectionProperty, BlockState, LevelAccessor, BlockPos, BiPredicate<LevelAccessor, BlockPos>)/call is", """
                        // Paper start - Don't load Chunks from Hoppers and other things
                        BlockState blockState = world.getBlockStateIfLoaded(blockPos);
                        if (blockState == null) {
                            return new DoubleBlockCombiner.NeighborCombineResult.Single<>(blockEntity);
                        }
                        // Paper end - Don't load Chunks from Hoppers and other things
        """);
    }
}
