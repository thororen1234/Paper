package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightningRodBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail LightningRodBlock", """

            // Paper start - optimize redstone (Alternate Current)
            @Override
            public boolean isSignalSourceTo(Level level, BlockPos pos, BlockState state, Direction dir) {
                return true;
            }

            @Override
            public boolean isDirectSignalSourceTo(Level level, BlockPos pos, BlockState state, Direction dir) {
                return state.getValue(FACING) == dir;
            }
            // Paper end
        """);
    }
}
