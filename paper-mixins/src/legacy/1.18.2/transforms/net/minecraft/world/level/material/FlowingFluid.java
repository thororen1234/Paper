package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlowingFluid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.19.4 {
            "FlowingFluid/spreadToSides(Level, BlockPos, FluidState, BlockState)/iblockdata1",
            //?} else {
            /*"FlowingFluid/spreadToSides(LevelAccessor, BlockPos, FluidState, BlockState)/iblockdata1",
            *///?}
            """
                        BlockState iblockdata1 = world.getBlockStateIfLoaded(blockposition1); // Paper
                        if (iblockdata1 == null) continue; // Paper
        """);
        source.replace(
            //? if >= 1.19.4 {
            "before FlowingFluid/getNewLiquid(Level, BlockPos, BlockState)/iblockdata1", "before FlowingFluid/getNewLiquid(Level, BlockPos, BlockState)/fluid",
            //?} else {
            /*"before FlowingFluid/getNewLiquid(LevelReader, BlockPos, BlockState)/iblockdata1", "before FlowingFluid/getNewLiquid(LevelReader, BlockPos, BlockState)/fluid",
            *///?}
            """

                    BlockState iblockdata1 = world.getBlockStateIfLoaded(blockposition1); // Paper
                    if (iblockdata1 == null) continue; // Paper
        """);
        source.replace("after FlowingFluid/spreadTo(LevelAccessor, BlockPos, BlockState, Direction, FluidState)/call isAir", "after FlowingFluid/spreadTo(LevelAccessor, BlockPos, BlockState, Direction, FluidState)/call beforeDestroyingBlock", """
                        this.beforeDestroyingBlock(world, pos, state, pos.relative(direction.getOpposite())); // Paper
        """);
        source.insert("tail FlowingFluid/beforeDestroyingBlock(LevelAccessor, BlockPos, BlockState)", """
            protected void beforeDestroyingBlock(LevelAccessor world, BlockPos pos, BlockState state, BlockPos source) { beforeDestroyingBlock(world, pos, state); } // Paper - add source parameter
        """);
        source.replace("before FlowingFluid/getSlopeDistance(LevelReader, BlockPos, int, Direction, BlockState, BlockPos, Short2ObjectMap<Pair<BlockState, FluidState>>, Short2BooleanMap)/pair", "after FlowingFluid/getSlopeDistance(LevelReader, BlockPos, int, Direction, BlockState, BlockPos, Short2ObjectMap<Pair<BlockState, FluidState>>, Short2BooleanMap)/iblockdata1 [1/2]", """
                        // Paper start - avoid loading chunks
                        Pair<BlockState, FluidState> pair = short2objectmap.get(short0);
                        if (pair == null) {
                            BlockState iblockdatax = world.getBlockStateIfLoaded(blockposition2);
                            if (iblockdatax == null) {
                                continue;
                            }
        """);
        source.replace("before FlowingFluid/getSlopeDistance(LevelReader, BlockPos, int, Direction, BlockState, BlockPos, Short2ObjectMap<Pair<BlockState, FluidState>>, Short2BooleanMap)/call of", "after FlowingFluid/getSlopeDistance(LevelReader, BlockPos, int, Direction, BlockState, BlockPos, Short2ObjectMap<Pair<BlockState, FluidState>>, Short2BooleanMap)/pair", """
                            pair = Pair.of(iblockdatax, iblockdatax.getFluidState());
                            short2objectmap.put(short0, pair);
                        }
                        // Paper end
        """);
        source.replace(
            //? if >= 1.19.4 {
            "before FlowingFluid/getSpread(Level, BlockPos, BlockState)/pair", "after FlowingFluid/getSpread(Level, BlockPos, BlockState)/iblockdata1 [1/2]",
            //?} else {
            /*"before FlowingFluid/getSpread(LevelReader, BlockPos, BlockState)/pair", "after FlowingFluid/getSpread(LevelReader, BlockPos, BlockState)/iblockdata1 [1/2]",
            *///?}
            """
                    // Paper start
                    Pair pair = (Pair) short2objectmap.get(short0);
                    if (pair == null) {
                        BlockState iblockdatax = world.getBlockStateIfLoaded(blockposition1);
                        if (iblockdatax == null) continue;
        """);
        source.replace(
            //? if >= 1.19.4 {
            "before FlowingFluid/getSpread(Level, BlockPos, BlockState)/call of", "after FlowingFluid/getSpread(Level, BlockPos, BlockState)/pair",
            //?} else {
            /*"before FlowingFluid/getSpread(LevelReader, BlockPos, BlockState)/call of", "after FlowingFluid/getSpread(LevelReader, BlockPos, BlockState)/pair",
            *///?}
            """
                        pair = Pair.of(iblockdatax, iblockdatax.getFluidState());
                        short2objectmap.put(short0, pair);
                    }
                    // Paper end
        """);
    }
}
