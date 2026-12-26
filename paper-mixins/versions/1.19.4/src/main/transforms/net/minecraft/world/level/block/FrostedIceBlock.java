package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FrostedIceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/pos", """
                if (!world.paperConfig().environment.frostedIce.enabled) return; // Paper - add ability to disable frosted ice
        """);
        source.replace("before FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/blockState", "before FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call is", """
                        BlockState blockState = world.getBlockStateIfLoaded(mutableBlockPos); // Paper
                        if (blockState == null) { continue; } // Paper
        """);
        source.replace("after FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call is", "tail FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [4/5]", """
                            world.scheduleTick(mutableBlockPos, this, Mth.nextInt(random, world.paperConfig().environment.frostedIce.delay.min, world.paperConfig().environment.frostedIce.delay.max)); // Paper - use configurable min/max delay
        """);
        source.replace("head FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [5/5]", "tail FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [5/5]", """
                    world.scheduleTick(pos, this, Mth.nextInt(random, world.paperConfig().environment.frostedIce.delay.min, world.paperConfig().environment.frostedIce.delay.max)); // Paper - use configurable min/max delay
        """);
        source.replace("FrostedIceBlock/fewerNeigboursThan(BlockGetter, BlockPos, int)/call is", """
                    // Paper start
                    BlockState blockState = world.getBlockStateIfLoaded(mutableBlockPos);
                    if (blockState != null && blockState.is(this)) {
                        // Paper end
        """);
    }
}
