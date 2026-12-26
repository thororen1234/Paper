package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TrappedChestBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TrappedChestBlock/getSignal(BlockState, BlockGetter, BlockPos, Direction)", """
            // Paper start - optimize redstone (Alternate Current)
            @Override
            public boolean isSignalSourceTo(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, Direction dir) {
                return true;
            }

            @Override
            public boolean isDirectSignalSourceTo(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, Direction dir) {
                return dir == Direction.UP;
            }
            // Paper end

        """);
    }
}
