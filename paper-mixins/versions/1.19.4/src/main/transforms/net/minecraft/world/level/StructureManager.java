package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head StructureManager/startsForStructure(ChunkPos, Predicate<Structure>)", "after StructureManager/startsForStructure(ChunkPos, Predicate<Structure>)/map", """
                // Paper start
                return this.startsForStructure(pos, predicate, null);
            }
            public List<StructureStart> startsForStructure(ChunkPos pos, Predicate<Structure> predicate, @Nullable ServerLevelAccessor levelAccessor) {
                Map<Structure, LongSet> map = (levelAccessor == null ? this.level : levelAccessor).getChunk(pos.x, pos.z, ChunkStatus.STRUCTURE_REFERENCES).getAllReferences();
                // Paper end
        """);
        source.insert("head StructureManager/getStructureWithPieceAt(BlockPos, TagKey<Structure>)", """
                // Paper start
                return this.getStructureWithPieceAt(pos, structureTag, null);
            }
            public StructureStart getStructureWithPieceAt(BlockPos pos, TagKey<Structure> structureTag, @Nullable ServerLevelAccessor levelAccessor) {
                // Paper end
        """);
        source.replace("after StructureManager/getStructureWithPieceAt(BlockPos, TagKey<Structure>)/call map", "before StructureManager/getStructureWithPieceAt(BlockPos, TagKey<Structure>)/if", """
                }, levelAccessor)) { // Paper
        """);
    }
}
