package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DaylightDetectorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DaylightDetectorBlock/newBlockEntity(BlockPos, BlockState)", """
            // Paper start - optimize redstone (Alternate Current)
            @Override
            public boolean isSignalSourceTo(Level level, BlockPos pos, BlockState state, Direction dir) {
                return true;
            }
            // Paper end

        """);
    }
}
