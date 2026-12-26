package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LiquidBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LiquidBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/parenthesized", "after LiquidBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call getType", """
                    world.scheduleTick(pos, state.getFluidState().getType(), this.getFlowSpeed(world, pos)); // Paper
        """);
        source.insert("after LiquidBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", """

            // Paper start - Get flow speed. Throttle if its water and flowing adjacent to lava
            public int getFlowSpeed(Level world, BlockPos blockposition) {
                if (this.material == net.minecraft.world.level.material.Material.WATER) {
                    if (
                        world.getMaterialIfLoaded(blockposition.north(1)) == net.minecraft.world.level.material.Material.LAVA ||
                        world.getMaterialIfLoaded(blockposition.south(1)) == net.minecraft.world.level.material.Material.LAVA ||
                        world.getMaterialIfLoaded(blockposition.west(1)) == net.minecraft.world.level.material.Material.LAVA ||
                        world.getMaterialIfLoaded(blockposition.east(1)) == net.minecraft.world.level.material.Material.LAVA
                    ) {
                        return world.paperConfig().environment.waterOverLavaFlowSpeed;
                    }
                }
                return this.fluid.getTickDelay(world);
            }
            // Paper end
        """);
        source.replace("after LiquidBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/parenthesized", "after LiquidBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/call getType", """
                    world.scheduleTick(pos, state.getFluidState().getType(), this.getFlowSpeed(world, pos)); // Paper
        """);
    }
}
