package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LiquidBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LiquidBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call getType", """
                    level.scheduleTick(pos, state.getFluidState().getType(), this.getFlowSpeed(level, pos)); // Paper - Configurable speed for water flowing over lava
        """);
        source.insert("before LiquidBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)", """
            // Paper start - Configurable speed for water flowing over lava
            public int getFlowSpeed(Level level, BlockPos pos) {
                if (net.minecraft.core.registries.BuiltInRegistries.FLUID.wrapAsHolder(this.fluid).is(FluidTags.WATER)) {
                    if (
                        isLava(level, pos.north()) ||
                        isLava(level, pos.south()) ||
                        isLava(level, pos.west()) ||
                        isLava(level, pos.east())
                    ) {
                        return level.paperConfig().environment.waterOverLavaFlowSpeed;
                    }
                }
                return this.fluid.getTickDelay(level);
            }

            private static boolean isLava(Level level, BlockPos pos) {
                final FluidState fluidState = level.getFluidIfLoaded(pos);
                return fluidState != null && fluidState.is(FluidTags.LAVA);
            }
            // Paper end - Configurable speed for water flowing over lava

        """);
        source.replace("LiquidBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call getType", """
                    level.scheduleTick(pos, state.getFluidState().getType(), this.getFlowSpeed(level, pos)); // Paper - Configurable speed for water flowing over lava
        """);
        source.replace("before LiquidBlock/shouldSpreadLiquid(Level, BlockPos, BlockState)/use convertToBlock", "after LiquidBlock/shouldSpreadLiquid(Level, BlockPos, BlockState)/call fizz [1/2]", """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level, pos, convertToBlock.defaultBlockState(), Block.UPDATE_ALL)) {
                                this.fizz(level, pos);
                            }
                            // CraftBukkit end
        """);
        source.replace("before LiquidBlock/shouldSpreadLiquid(Level, BlockPos, BlockState)/access BASALT", "after LiquidBlock/shouldSpreadLiquid(Level, BlockPos, BlockState)/call fizz [2/2]", """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level, pos, Blocks.BASALT.defaultBlockState(), Block.UPDATE_ALL)) {
                                this.fizz(level, pos);
                            }
                            // CraftBukkit end
        """);
    }
}
