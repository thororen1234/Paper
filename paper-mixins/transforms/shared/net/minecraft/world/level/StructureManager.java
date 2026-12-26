package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StructureManager/startsForStructure(int, int, Predicate<Structure>)/call getChunk", """
                // Paper start - Fix swamp hut cat generation deadlock
                return this.startsForStructure(sectionX, sectionZ, matcher, null);
            }

            public List<StructureStart> startsForStructure(final int sectionX, final int sectionZ, final Predicate<Structure> matcher, final @Nullable LevelAccessor levelAccessor) {
                Map<Structure, LongSet> allReferences = (levelAccessor == null ? this.level : levelAccessor).getChunk(sectionX, sectionZ, ChunkStatus.STRUCTURE_REFERENCES).getAllReferences();
                // Paper end - Fix swamp hut cat generation deadlock
        """);
        if (source.version().equals("26.3")) {
            source.replace("StructureManager/getStructureWithPieceAt(BlockPos, HolderSet<Structure>)/call getStructureWithPieceAt", """
                    // Paper start - Fix swamp hut cat generation deadlock
                    return this.getStructureWithPieceAt(blockPos, structures, null);
                }
                public StructureStart getStructureWithPieceAt(final BlockPos blockPos, final HolderSet<Structure> structures, final @Nullable ServerLevelAccessor levelAccessor) {
                    return this.getStructureWithPieceAt(blockPos, structures::contains, levelAccessor);
                    // Paper end - Fix swamp hut cat generation deadlock
            """);
            source.insert("before StructureManager/getStructureWithPieceAt(BlockPos, Predicate<Holder<Structure>>)/call getX", """
                    // Paper start - Fix swamp hut cat generation deadlock
                    return this.getStructureWithPieceAt(blockPos, predicate, null);
                }

                public StructureStart getStructureWithPieceAt(final BlockPos blockPos, final TagKey<Structure> structureTag, final @Nullable ServerLevelAccessor levelAccessor) {
                    return this.getStructureWithPieceAt(blockPos, structure -> structure.is(structureTag), levelAccessor);
                }

                public StructureStart getStructureWithPieceAt(final BlockPos blockPos, final Predicate<Holder<Structure>> predicate, final @Nullable ServerLevelAccessor levelAccessor) {
                    // Paper end - Fix swamp hut cat generation deadlock
            """);
        } else {
            source.replace("StructureManager/getStructureWithPieceAt(BlockPos, HolderSet<Structure>)/call getStructureWithPieceAt", """
                    // Paper start - Fix swamp hut cat generation deadlock
                    return this.getStructureWithPieceAt(blockPos, structures, null);
                }
                public @Nullable StructureStart getStructureWithPieceAt(final BlockPos blockPos, final HolderSet<Structure> structures, final @Nullable ServerLevelAccessor levelAccessor) {
                    return this.getStructureWithPieceAt(blockPos, structures::contains, levelAccessor);
                    // Paper end - Fix swamp hut cat generation deadlock
            """);
            source.insert("before StructureManager/getStructureWithPieceAt(BlockPos, Predicate<Holder<Structure>>)/call getX", """
                    // Paper start - Fix swamp hut cat generation deadlock
                    return this.getStructureWithPieceAt(blockPos, predicate, null);
                }

                public @Nullable StructureStart getStructureWithPieceAt(final BlockPos blockPos, final TagKey<Structure> structureTag, final @Nullable ServerLevelAccessor levelAccessor) {
                    return this.getStructureWithPieceAt(blockPos, structure -> structure.is(structureTag), levelAccessor);
                }

                public @Nullable StructureStart getStructureWithPieceAt(final BlockPos blockPos, final Predicate<Holder<Structure>> predicate, final @Nullable ServerLevelAccessor levelAccessor) {
                    // Paper end - Fix swamp hut cat generation deadlock
            """);
        }
        source.replace("StructureManager/getStructureWithPieceAt(BlockPos, Predicate<Holder<Structure>>)/call matching", """
                for (StructureStart structureStart : this.startsForStructure(sectionX, sectionZ, this.matching(predicate), levelAccessor)) { // Paper - Fix swamp hut cat generation deadlock
        """);
    }
}
