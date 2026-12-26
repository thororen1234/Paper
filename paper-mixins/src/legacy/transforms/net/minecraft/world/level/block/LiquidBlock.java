package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LiquidBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LiquidBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/parenthesized", "after LiquidBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call getType", """
                    world.scheduleTick(pos, state.getFluidState().getType(), this.getFlowSpeed(world, pos)); // Paper - Configurable speed for water flowing over lava
        """);
        source.insert("after LiquidBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", """

            // Paper start - Configurable speed for water flowing over lava
            public int getFlowSpeed(Level world, BlockPos blockposition) {
                if (net.minecraft.core.registries.BuiltInRegistries.FLUID.wrapAsHolder(this.fluid).is(FluidTags.WATER)) {
                    if (
                        isLava(world, blockposition.north(1)) ||
                        isLava(world, blockposition.south(1)) ||
                        isLava(world, blockposition.west(1)) ||
                        isLava(world, blockposition.east(1))
                    ) {
                        return world.paperConfig().environment.waterOverLavaFlowSpeed;
                    }
                }
                return this.fluid.getTickDelay(world);
            }
            private static boolean isLava(Level world, BlockPos blockPos) {
                final FluidState fluidState = world.getFluidIfLoaded(blockPos);
                return fluidState != null && fluidState.is(FluidTags.LAVA);
            }
            // Paper end - Configurable speed for water flowing over lava
        """);
        source.replace("after LiquidBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/parenthesized", "after LiquidBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/call getType", """
                    world.scheduleTick(pos, state.getFluidState().getType(), this.getFlowSpeed(world, pos)); // Paper - Configurable speed for water flowing over lava
        """);
    }
}
