package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EmptyBlockGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EmptyBlockGetter/getBlockState(BlockPos)", """
            // Paper start - If loaded util
            @Override
            public final FluidState getFluidIfLoaded(BlockPos blockposition) {
                return Fluids.EMPTY.defaultFluidState();
            }

            @Override
            public final BlockState getBlockStateIfLoaded(BlockPos blockposition) {
                return Blocks.AIR.defaultBlockState();
            }
            // Paper end

        """);
    }
}
