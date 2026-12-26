package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WaterFluid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WaterFluid/beforeDestroyingBlock(LevelAccessor, BlockPos, BlockState)", """
            // Paper start - Add BlockBreakBlockEvent
            @Override
            protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state, BlockPos source) {
                BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
                Block.dropResources(state, (Level) level, pos, blockEntity, source);
            }
            // Paper end - Add BlockBreakBlockEvent

        """);
        source.replace("WaterFluid/getExplosionResistance()/float_literal", """
                return Blocks.WATER.getExplosionResistance(); // Paper - Get explosion resistance from actual block
        """);
    }
}
