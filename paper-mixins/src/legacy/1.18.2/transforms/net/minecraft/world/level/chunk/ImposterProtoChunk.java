package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ImposterProtoChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.20.4 {
            "before ImposterProtoChunk/getBlockEntity(BlockPos)",
            //?} else {
            /*"before ImposterProtoChunk/<init>(LevelChunk, boolean)",
            *///?}
            """
            // Paper start - rewrite light engine
            @Override
            public ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] getBlockNibbles() {
                return this.wrapped.getBlockNibbles();
            }

            @Override
            public void setBlockNibbles(final ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] nibbles) {
                this.wrapped.setBlockNibbles(nibbles);
            }

            @Override
            public ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] getSkyNibbles() {
                return this.wrapped.getSkyNibbles();
            }

            @Override
            public void setSkyNibbles(final ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] nibbles) {
                this.wrapped.setSkyNibbles(nibbles);
            }

            @Override
            public boolean[] getSkyEmptinessMap() {
                return this.wrapped.getSkyEmptinessMap();
            }

            @Override
            public void setSkyEmptinessMap(final boolean[] emptinessMap) {
                this.wrapped.setSkyEmptinessMap(emptinessMap);
            }

            @Override
            public boolean[] getBlockEmptinessMap() {
                return this.wrapped.getBlockEmptinessMap();
            }

            @Override
            public void setBlockEmptinessMap(final boolean[] emptinessMap) {
                this.wrapped.setBlockEmptinessMap(emptinessMap);
            }
            // Paper end - rewrite light engine

        """);
        source.insert("after ImposterProtoChunk/getBlockState(BlockPos)", """
            // Paper start
            @Override
            public final BlockState getBlockState(final int x, final int y, final int z) {
                return this.wrapped.getBlockStateFinal(x, y, z);
            }
            // Paper end
        """);
    }
}
