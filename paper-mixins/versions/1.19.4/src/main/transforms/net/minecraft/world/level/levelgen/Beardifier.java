package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Beardifier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/structure", """
                // Paper start - replace for each
                for (net.minecraft.world.level.levelgen.structure.StructureStart start : world.startsForStructure(pos, (structure) -> {
        """);
        source.replace("Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/start", """
                })) { // Paper end
        """);
        source.replace("after Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/jigsawJunction", "after Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/plus", """
                                    // Paper start - decompile fix
                                    int i2 = jigsawJunction.getSourceX();
                                    int j2 = jigsawJunction.getSourceZ();
                                    if (i2 > i - 12 && j2 > j - 12 && i2 < i + 15 + 12 && j2 < j + 15 + 12) {
                                        // Paper end
        """);
        source.replace("tail Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/block [3/10]", "after Beardifier/forStructuresInChunk(StructureManager, ChunkPos)/call forEach", """
                } // Paper
        """);
    }
}
