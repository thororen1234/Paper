package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FrostedIceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, Random)/pos", """
                if (!world.paperConfig.frostedIceEnabled) return; // Paper - add ability to disable frosted ice
        """);
        source.replace("before FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, Random)/blockState", "before FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, Random)/call is", """
                        BlockState blockState = world.getTypeIfLoaded(mutableBlockPos); // Paper
                        if (blockState == null) { continue; } // Paper
        """);
        source.replace("after FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, Random)/call is", "tail FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, Random)/block [4/5]", """
                            world.getBlockTicks().scheduleTick(mutableBlockPos, this, Mth.nextInt(random, world.paperConfig.frostedIceDelayMin, world.paperConfig.frostedIceDelayMax)); // Paper - use configurable min/max delay
        """);
        source.replace("head FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, Random)/block [5/5]", "tail FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, Random)/block [5/5]", """
                    world.getBlockTicks().scheduleTick(pos, this, Mth.nextInt(random, world.paperConfig.frostedIceDelayMin, world.paperConfig.frostedIceDelayMax)); // Paper - use configurable min/max delay
        """);
        source.replace("FrostedIceBlock/fewerNeigboursThan(BlockGetter, BlockPos, int)/call is", """
                    // Paper start
                    BlockState blockState = world.getTypeIfLoaded(mutableBlockPos);
                    if (blockState != null && blockState.is(this)) {
                        // Paper end
        """);
    }
}
