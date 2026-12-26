package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Beardifier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/structure", "after Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/start", """
                // Paper start - Perf: Remove streams from hot code
                for (net.minecraft.world.level.levelgen.structure.StructureStart start : world.startsForStructure(pos, (structure) -> {
                    return structure.terrainAdaptation() != TerrainAdjustment.NONE;
                })) { // Paper end - Perf: Remove streams from hot code
        """);
        source.replace(
            //? if >= 1.21.3 {
            "tail Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/block [2/9]", "after Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/call forEach",
            //?} else {
            /*"tail Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/block [2/9]", "before Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/return",
            *///?}
            """
                } // Paper - Perf: Remove streams from hot code
        """);
    }
}
