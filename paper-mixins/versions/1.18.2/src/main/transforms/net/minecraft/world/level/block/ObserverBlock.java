package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ObserverBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ObserverBlock/getDirectSignal(BlockState, BlockGetter, BlockPos, Direction)", """
            // Paper start - optimize redstone (Alternate Current)
            @Override
            public boolean isSignalSourceTo(Level level, BlockPos pos, BlockState state, Direction dir) {
                return state.getValue(FACING) == dir;
            }

            @Override
            public boolean isDirectSignalSourceTo(Level level, BlockPos pos, BlockState state, Direction dir) {
                return state.getValue(FACING) == dir;
            }
            // Paper end

        """);
    }
}
