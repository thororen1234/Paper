package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EmptyBlockAndTintGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EmptyBlockAndTintGetter/getFluidState(BlockPos)", """
            // Paper start
            @Override
            public @org.jetbrains.annotations.Nullable BlockState getBlockStateIfLoaded(final BlockPos blockposition) {
                return null;
            }

            @Override
            public @org.jetbrains.annotations.Nullable FluidState getFluidIfLoaded(final BlockPos blockposition) {
                return null;
            }
            // Paper end

        """);
    }
}
