package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureFeatureManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StructureFeatureManager/getStartForFeature(SectionPos, StructureFeature<?>, FeatureAccess)", """
            // Paper start - remove structure streams - based on method above
            public java.util.List<StructureStart<?>> streamlessStartsForFeature(SectionPos sectionPosition, StructureFeature<?> structureGenerator) {
                java.util.List<StructureStart<?>> list = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                for (Long curLong : this.level.getChunk(sectionPosition.x(), sectionPosition.z(), ChunkStatus.STRUCTURE_REFERENCES).getReferencesForFeature(structureGenerator)) {
                    SectionPos sectionPosition1 = SectionPos.of(new ChunkPos(curLong), 0);
                    StructureStart<?> structurestart = getStartForFeature(sectionPosition1, structureGenerator, this.level.getChunk(sectionPosition1.x(), sectionPosition1.z(), ChunkStatus.STRUCTURE_STARTS));
                    if (structurestart != null && structurestart.isValid()) {
                        list.add(structurestart);
                    }
                }
                return list;
            }
            // Paper end

        """);
        source.replace("head StructureFeatureManager/getStructureAt(BlockPos, boolean, StructureFeature<?>)", "tail StructureFeatureManager/getStructureAt(BlockPos, boolean, StructureFeature<?>)", """
                // Paper start - remove structure streams
                for (StructureStart<?> structureStart : streamlessStartsForFeature(SectionPos.of(pos), feature)) {
                    if (matchChildren) {
                        for (net.minecraft.world.level.levelgen.structure.StructurePiece piece : structureStart.getPieces()) {
                            if (piece.getBoundingBox().isInside(pos)) {
                                return structureStart;
                            }
                        }
                    } else if (structureStart.getBoundingBox().isInside(pos)) {
                        return structureStart;
                    }
                }
                return StructureStart.INVALID_START;
                // Paper end
        """);
    }
}
