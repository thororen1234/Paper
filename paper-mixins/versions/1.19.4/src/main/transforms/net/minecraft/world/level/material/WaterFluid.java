package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WaterFluid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WaterFluid/beforeDestroyingBlock(LevelAccessor, BlockPos, BlockState)", """
            // Paper start
            @Override
            protected void beforeDestroyingBlock(LevelAccessor world, BlockPos pos, BlockState state,  BlockPos source) {
                BlockEntity tileentity = state.hasBlockEntity() ? world.getBlockEntity(pos) : null;
                Block.dropResources(state, world, pos, tileentity, source);
            }
            // Paper end
        """);
    }
}
