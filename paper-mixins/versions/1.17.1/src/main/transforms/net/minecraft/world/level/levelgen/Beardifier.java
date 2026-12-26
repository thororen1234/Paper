package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Beardifier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Beardifier/<init>(StructureFeatureManager, ChunkAccess)/start", """
                    for (net.minecraft.world.level.levelgen.structure.StructureStart<?> start : accessor.streamlessStartsForFeature(SectionPos.of(chunkPos, 0), structureFeature)) { // Paper - remove structure streams
        """);
        source.replace("tail Beardifier/<init>(StructureFeatureManager, ChunkAccess)/block [3/10]", "after Beardifier/<init>(StructureFeatureManager, ChunkAccess)/call forEach", """
                    } // Paper - remove structure streams
        """);
    }
}
