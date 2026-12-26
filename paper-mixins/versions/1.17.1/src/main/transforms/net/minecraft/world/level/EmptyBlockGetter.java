package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EmptyBlockGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EmptyBlockGetter/getBlockEntity(BlockPos)", """

            // Paper start - If loaded util
            @Override
            public FluidState getFluidIfLoaded(BlockPos blockposition) {
                return this.getFluidState(blockposition);
            }

            @Override
            public BlockState getTypeIfLoaded(BlockPos blockposition) {
                return this.getBlockState(blockposition);
            }
            // Paper end
        """);
    }
}
