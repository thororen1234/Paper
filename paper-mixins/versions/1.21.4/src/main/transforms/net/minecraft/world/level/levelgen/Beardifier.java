package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Beardifier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/structure", "after Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/structureStart", """
                // Paper start - Perf: Remove streams from hot code
                for (net.minecraft.world.level.levelgen.structure.StructureStart structureStart : structureManager.startsForStructure(chunkPos, structure -> {
                    return structure.terrainAdaptation() != TerrainAdjustment.NONE;
                })) { // Paper end - Perf: Remove streams from hot code
        """);
        source.replace("tail Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/block [2/9]", "after Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/call forEach", """
                } // Paper - Perf: Remove streams from hot code
        """);
    }
}
