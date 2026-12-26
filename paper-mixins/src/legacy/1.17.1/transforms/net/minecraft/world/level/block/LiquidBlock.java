package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LiquidBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access FluidState", """
        import net.minecraft.world.level.material.Material;
        """);
        //? if >= 1.18.2 {
        source.replace("after LiquidBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/parenthesized", "after LiquidBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call getType", """
                    world.scheduleTick(pos, state.getFluidState().getType(), this.getFlowSpeed(world, pos)); // Paper
        """);
        //?} else {
        /*source.replace("LiquidBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/type_cast", """
                    world.getLiquidTicks().scheduleTick(pos, state.getFluidState().getType(), this.getFlowSpeed(world, pos)); // Paper
        """);
        *///?}
        source.insert("after LiquidBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", """

            // Paper start - Get flow speed. Throttle if its water and flowing adjacent to lava
            public int getFlowSpeed(Level world, BlockPos blockposition) {
                if (this.material == Material.WATER) {
                    if (
                        world.getMaterialIfLoaded(blockposition.north(1)) == Material.LAVA ||
                        world.getMaterialIfLoaded(blockposition.south(1)) == Material.LAVA ||
                        world.getMaterialIfLoaded(blockposition.west(1)) == Material.LAVA ||
                        world.getMaterialIfLoaded(blockposition.east(1)) == Material.LAVA
                    ) {
                        return world.paperConfig.waterOverLavaFlowSpeed;
                    }
                }
                return this.fluid.getTickDelay(world);
            }
            // Paper end
        """);
        //? if >= 1.18.2 {
        source.replace("after LiquidBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/parenthesized", "after LiquidBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/call getType", """
                    world.scheduleTick(pos, state.getFluidState().getType(), this.getFlowSpeed(world, pos)); // Paper
        """);
        //?} else {
        /*source.replace("LiquidBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/type_cast", """
                    world.getLiquidTicks().scheduleTick(pos, state.getFluidState().getType(), this.getFlowSpeed(world, pos)); // Paper
        """);
        *///?}
    }
}
