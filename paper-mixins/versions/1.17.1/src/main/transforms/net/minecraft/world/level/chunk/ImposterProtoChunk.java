package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ImposterProtoChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use it", """
        import ca.spottedleaf.starlight.light.SWMRNibbleArray;
        """);
        source.replace("head ImposterProtoChunk/<init>(LevelChunk)", "after ImposterProtoChunk/<init>(LevelChunk)/call super", """
                super(wrapped.getPos(), UpgradeData.EMPTY, wrapped, wrapped.level); // Paper - add level
        """);
        source.insert("after ImposterProtoChunk/<init>(LevelChunk)", """

            // Paper start - rewrite light engine
            @Override
            public SWMRNibbleArray[] getBlockNibbles() {
                return this.getWrapped().getBlockNibbles();
            }

            @Override
            public void setBlockNibbles(SWMRNibbleArray[] nibbles) {
                this.getWrapped().setBlockNibbles(nibbles);
            }

            @Override
            public SWMRNibbleArray[] getSkyNibbles() {
                return this.getWrapped().getSkyNibbles();
            }

            @Override
            public void setSkyNibbles(SWMRNibbleArray[] nibbles) {
                this.getWrapped().setSkyNibbles(nibbles);
            }

            @Override
            public boolean[] getSkyEmptinessMap() {
                return this.getWrapped().getSkyEmptinessMap();
            }

            @Override
            public void setSkyEmptinessMap(boolean[] emptinessMap) {
                this.getWrapped().setSkyEmptinessMap(emptinessMap);
            }

            @Override
            public boolean[] getBlockEmptinessMap() {
                return this.getWrapped().getBlockEmptinessMap();
            }

            @Override
            public void setBlockEmptinessMap(boolean[] emptinessMap) {
                this.getWrapped().setBlockEmptinessMap(emptinessMap);
            }
            // Paper end - rewrite light engine
        """);
        source.insert("after ImposterProtoChunk/getBlockState(BlockPos)", """
            // Paper start
            public final BlockState getType(final int x, final int y, final int z) {
                return this.wrapped.getBlockData(x, y, z);
            }
            // Paper end
        """);
    }
}
