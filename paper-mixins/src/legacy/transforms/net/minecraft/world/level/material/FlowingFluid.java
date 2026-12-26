package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlowingFluid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FlowingFluid/spreadToSides(Level, BlockPos, FluidState, BlockState)/iblockdata1", """
                        BlockState iblockdata1 = world.getBlockStateIfLoaded(blockposition1); // Paper - Prevent chunk loading from fluid flowing
                        if (iblockdata1 == null) continue; // Paper - Prevent chunk loading from fluid flowing
        """);
        source.replace("before FlowingFluid/getNewLiquid(Level, BlockPos, BlockState)/iblockdata1", "before FlowingFluid/getNewLiquid(Level, BlockPos, BlockState)/fluid", """
                    BlockState iblockdata1 = world.getBlockStateIfLoaded(blockposition1); // Paper - Prevent chunk loading from fluid flowing
                    if (iblockdata1 == null) continue; // Paper - Prevent chunk loading from fluid flowing
        """);
        //? if < 1.21.1 {
        /*source.insert("head FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)", """
                // Paper start - optimise collisions
                if (state.emptyCollisionShape() & fromState.emptyCollisionShape()) {
                    // don't even try to cache simple cases
                    return true;
                }

                if (state.occludesFullBlock() | fromState.occludesFullBlock()) {
                    // don't even try to cache simple cases
                    return false;
                }
                // Paper end - optimise collisions
        """);
        *///?}
        source.replace("after FlowingFluid/spreadTo(LevelAccessor, BlockPos, BlockState, Direction, FluidState)/call isAir", "after FlowingFluid/spreadTo(LevelAccessor, BlockPos, BlockState, Direction, FluidState)/call beforeDestroyingBlock", """
                        this.beforeDestroyingBlock(world, pos, state, pos.relative(direction.getOpposite())); // Paper - Add BlockBreakBlockEvent
        """);
        source.insert("tail FlowingFluid/beforeDestroyingBlock(LevelAccessor, BlockPos, BlockState)", """
            protected void beforeDestroyingBlock(LevelAccessor world, BlockPos pos, BlockState state, BlockPos source) { beforeDestroyingBlock(world, pos, state); } // Paper - Add BlockBreakBlockEvent
        """);
        source.replace("before FlowingFluid/getSlopeDistance(LevelReader, BlockPos, int, Direction, BlockState, BlockPos, Short2ObjectMap<Pair<BlockState, FluidState>>, Short2BooleanMap)/pair", "after FlowingFluid/getSlopeDistance(LevelReader, BlockPos, int, Direction, BlockState, BlockPos, Short2ObjectMap<Pair<BlockState, FluidState>>, Short2BooleanMap)/iblockdata1 [1/2]", """
                        // Paper start - Prevent chunk loading from fluid flowing
                        Pair<BlockState, FluidState> pair = stateCache.get(short0);
                        if (pair == null) {
                            BlockState iblockdatax = world.getBlockStateIfLoaded(blockposition2);
                            if (iblockdatax == null) {
                                continue;
                            }
        """);
        source.replace("before FlowingFluid/getSlopeDistance(LevelReader, BlockPos, int, Direction, BlockState, BlockPos, Short2ObjectMap<Pair<BlockState, FluidState>>, Short2BooleanMap)/call of", "after FlowingFluid/getSlopeDistance(LevelReader, BlockPos, int, Direction, BlockState, BlockPos, Short2ObjectMap<Pair<BlockState, FluidState>>, Short2BooleanMap)/pair", """
                            pair = Pair.of(iblockdatax, iblockdatax.getFluidState());
                            stateCache.put(short0, pair);
                        }
                        // Paper end - Prevent chunk loading from fluid flowing
        """);
        source.replace("before FlowingFluid/getSpread(Level, BlockPos, BlockState)/pair", "after FlowingFluid/getSpread(Level, BlockPos, BlockState)/iblockdata1 [1/2]", """
                    // Paper start - Prevent chunk loading from fluid flowing
                    Pair pair = (Pair) short2objectmap.get(short0);
                    if (pair == null) {
                        BlockState iblockdatax = world.getBlockStateIfLoaded(blockposition1);
                        if (iblockdatax == null) continue;
        """);
        source.replace("before FlowingFluid/getSpread(Level, BlockPos, BlockState)/call of", "after FlowingFluid/getSpread(Level, BlockPos, BlockState)/pair", """
                        pair = Pair.of(iblockdatax, iblockdatax.getFluidState());
                        short2objectmap.put(short0, pair);
                    }
                    // Paper end - Prevent chunk loading from fluid flowing
        """);
    }
}
