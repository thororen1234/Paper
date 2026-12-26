package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head StructureManager/startsForStructure(ChunkPos, Predicate<Structure>)", "after StructureManager/startsForStructure(ChunkPos, Predicate<Structure>)/map", """
                // Paper start - Fix swamp hut cat generation deadlock
                return this.startsForStructure(pos, predicate, null);
            }
            public List<StructureStart> startsForStructure(ChunkPos pos, Predicate<Structure> predicate, @Nullable ServerLevelAccessor levelAccessor) {
                Map<Structure, LongSet> map = (levelAccessor == null ? this.level : levelAccessor).getChunk(pos.x, pos.z, ChunkStatus.STRUCTURE_REFERENCES).getAllReferences();
                // Paper end - Fix swamp hut cat generation deadlock
        """);
        source.insert("head StructureManager/getStructureWithPieceAt(BlockPos, Predicate<Holder<Structure>>)", """
                // Paper start - Fix swamp hut cat generation deadlock
                return this.getStructureWithPieceAt(pos, predicate, null);
            }

            public StructureStart getStructureWithPieceAt(BlockPos pos, TagKey<Structure> tag, @Nullable ServerLevelAccessor levelAccessor) {
                return this.getStructureWithPieceAt(pos, structure -> structure.is(tag), levelAccessor);
            }

            public StructureStart getStructureWithPieceAt(BlockPos pos, Predicate<Holder<Structure>> predicate, @Nullable ServerLevelAccessor levelAccessor) {
                // Paper end - Fix swamp hut cat generation deadlock
        """);
        //? if >= 1.21.3 {
        source.replace("StructureManager/getStructureWithPieceAt(BlockPos, Predicate<Holder<Structure>>)/call get", """
                    new ChunkPos(pos), structure -> registry.get(registry.getId(structure)).map(predicate::test).orElse(false), levelAccessor // Paper - Fix swamp hut cat generation deadlock
        """);
        //?} else {
        /*source.replace("StructureManager/getStructureWithPieceAt(BlockPos, Predicate<Holder<Structure>>)/call map", """
                    new ChunkPos(pos), structure -> registry.getHolder(registry.getId(structure)).map(predicate::test).orElse(false), levelAccessor // Paper - Fix swamp hut cat generation deadlock
        """);
        *///?}
    }
}
