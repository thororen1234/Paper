package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LeverBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LeverBlock/updateNeighbours(BlockState, Level, BlockPos)", """
            // Paper start - optimize redstone (Alternate Current)
            @Override
            public boolean isSignalSourceTo(Level level, BlockPos pos, BlockState state, Direction dir) {
                return true;
            }

            @Override
            public boolean isDirectSignalSourceTo(Level level, BlockPos pos, BlockState state, Direction dir) {
                return getConnectedDirection(state) == dir;
            }
            // Paper end

        """);
    }
}
