package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WaterFluid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WaterFluid/canConvertToSource(ServerLevel)", "before WaterFluid/beforeDestroyingBlock(LevelAccessor, BlockPos, BlockState)", """
            // Paper start - Add BlockBreakBlockEvent
             @Override
            protected void beforeDestroyingBlock(LevelAccessor world, BlockPos pos, BlockState state, BlockPos source) {
                BlockEntity tileentity = state.hasBlockEntity() ? world.getBlockEntity(pos) : null;
                Block.dropResources(state, world, pos, tileentity, source);
            }
            // Paper end - Add BlockBreakBlockEvent
        """);
        source.replace("head WaterFluid/getExplosionResistance()/block", "tail WaterFluid/getExplosionResistance()", """
                return Blocks.WATER.getExplosionResistance(); // Paper - Get explosion resistance from actual block
        """);
    }
}
