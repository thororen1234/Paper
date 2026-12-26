package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EmptyLevelChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EmptyLevelChunk/getBlockState(BlockPos)", """
            // Paper start - starlight
            @Override
            public ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] getBlockNibbles() {
                return ca.spottedleaf.starlight.common.light.StarLightEngine.getFilledEmptyLight(this.getLevel());
            }

            @Override
            public void setBlockNibbles(final ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] nibbles) {}

            @Override
            public ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] getSkyNibbles() {
                return ca.spottedleaf.starlight.common.light.StarLightEngine.getFilledEmptyLight(this.getLevel());
            }

            @Override
            public void setSkyNibbles(final ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] nibbles) {}

            @Override
            public boolean[] getSkyEmptinessMap() {
                return null;
            }

            @Override
            public void setSkyEmptinessMap(final boolean[] emptinessMap) {}

            @Override
            public boolean[] getBlockEmptinessMap() {
                return null;
            }

            @Override
            public void setBlockEmptinessMap(final boolean[] emptinessMap) {}
            // Paper end - starlight

        """);
        source.insert("after EmptyLevelChunk/getBlockState(BlockPos)", """
            // Paper start
            @Override
            public BlockState getBlockState(final int x, final int y, final int z) {
                return Blocks.VOID_AIR.defaultBlockState();
            }
            // Paper end
        """);
    }
}
