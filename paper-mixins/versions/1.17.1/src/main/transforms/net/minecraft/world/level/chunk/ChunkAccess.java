package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ChunkAccess/setBlockState(BlockPos, BlockState, boolean)", """
            default void setLastSaved(long ticks) {}
            // Paper start
            default boolean generateFlatBedrock() {
                if (this.getLevel() != null) {
                    return this.getLevel().paperConfig.generateFlatBedrock;
                }
                return false;
            }

            net.minecraft.world.level.Level getLevel();
            // Paper end

            // Paper start
            default ca.spottedleaf.starlight.light.SWMRNibbleArray[] getBlockNibbles() {
                throw new UnsupportedOperationException(this.getClass().getName());
            }
            default void setBlockNibbles(ca.spottedleaf.starlight.light.SWMRNibbleArray[] nibbles) {
                throw new UnsupportedOperationException(this.getClass().getName());
            }

            default ca.spottedleaf.starlight.light.SWMRNibbleArray[] getSkyNibbles() {
                throw new UnsupportedOperationException(this.getClass().getName());
            }
            default void setSkyNibbles(ca.spottedleaf.starlight.light.SWMRNibbleArray[] nibbles) {
                throw new UnsupportedOperationException(this.getClass().getName());
            }
            public default boolean[] getSkyEmptinessMap() {
                throw new UnsupportedOperationException(this.getClass().getName());
            }
            public default void setSkyEmptinessMap(final boolean[] emptinessMap) {
                throw new UnsupportedOperationException(this.getClass().getName());
            }

            public default boolean[] getBlockEmptinessMap() {
                throw new UnsupportedOperationException(this.getClass().getName());
            }

            public default void setBlockEmptinessMap(final boolean[] emptinessMap) {
                throw new UnsupportedOperationException(this.getClass().getName());
            }
            // Paper end

            BlockState getType(final int x, final int y, final int z); // Paper
        """);
        source.replace("after ChunkAccess/getOrCreateSection(int)/equal_to", "after ChunkAccess/getOrCreateSection(int)/assignment", """
                    levelChunkSections[yIndex] = new LevelChunkSection(this.getSectionYFromSectionIndex(yIndex), this, this.getLevel(), true); // Paper - Anti-Xray - Add parameters
        """);
    }
}
