package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class LevelChunkEdits {

    private LevelChunkEdits() {
    }

    public static void addLoadedBlockAccess(final Source source) {
        source.insert("before LevelChunk/getFluidState(BlockPos)", """
            // Paper start - If loaded util
            @Override
            public final FluidState getFluidIfLoaded(BlockPos blockposition) {
                return this.getFluidState(blockposition);
            }

            @Override
            public final BlockState getBlockStateIfLoaded(BlockPos blockposition) {
                return this.getBlockState(blockposition);
            }
            // Paper end

        """);
    }
}
