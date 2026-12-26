package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FrostedIceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to", """
                if (!level.paperConfig().environment.frostedIce.enabled) return; // Paper - Frosted ice options
        """);
        source.replace("after FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call is", "tail FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [4/5]", """
                            level.scheduleTick(mutableBlockPos, this, Mth.nextInt(random, level.paperConfig().environment.frostedIce.delay.min, level.paperConfig().environment.frostedIce.delay.max)); // Paper - Frosted ice options
        """);
        source.replace("head FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [5/5]", "tail FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [5/5]", """
                    level.scheduleTick(pos, this, Mth.nextInt(random, level.paperConfig().environment.frostedIce.delay.min, level.paperConfig().environment.frostedIce.delay.max)); // Paper - Frosted ice options
        """);
    }
}
