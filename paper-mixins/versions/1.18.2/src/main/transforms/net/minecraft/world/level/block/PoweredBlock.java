package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PoweredBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PoweredBlock/getSignal(BlockState, BlockGetter, BlockPos, Direction)", """
            // Paper start - optimize redstone (Alternate Current)
            @Override
            public boolean isSignalSourceTo(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, Direction dir) {
                return true;
            }
            // Paper end

        """);
    }
}
