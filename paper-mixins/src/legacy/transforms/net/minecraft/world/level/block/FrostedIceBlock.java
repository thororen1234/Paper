package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FrostedIceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to",
            //?} else {
            /*"after FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/pos",
            *///?}
            """
                if (!world.paperConfig().environment.frostedIce.enabled) return; // Paper - Frosted ice options
        """);
        source.replace("after FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call is", "tail FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [4/5]", """
                            world.scheduleTick(mutableBlockPos, this, Mth.nextInt(random, world.paperConfig().environment.frostedIce.delay.min, world.paperConfig().environment.frostedIce.delay.max)); // Paper - Frosted ice options
        """);
        source.replace("head FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [5/5]", "tail FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [5/5]", """
                    world.scheduleTick(pos, this, Mth.nextInt(random, world.paperConfig().environment.frostedIce.delay.min, world.paperConfig().environment.frostedIce.delay.max)); // Paper - Frosted ice options
        """);
    }
}
