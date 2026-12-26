package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Beardifier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access StructurePiece", """
        import net.minecraft.world.level.levelgen.structure.StructureStart;
        """);
        source.replace("before Beardifier/<init>(StructureFeatureManager, ChunkAccess)/call forEach", "before Beardifier/<init>(StructureFeatureManager, ChunkAccess)/return", """
                // Paper start - replace for each
                for (StructureStart start : structureAccessor.startsForFeature(SectionPos.bottomOf(chunk), (configuredStructureFeature) -> {
        """);
        source.replace("after Beardifier/<init>(StructureFeatureManager, ChunkAccess)/return", "after Beardifier/<init>(StructureFeatureManager, ChunkAccess)/start", """
                })) { // Paper end
        """);
        source.replace("tail Beardifier/<init>(StructureFeatureManager, ChunkAccess)/block [3/10]", "after Beardifier/<init>(StructureFeatureManager, ChunkAccess)/call forEach", """
                } // Paper
        """);
    }
}
