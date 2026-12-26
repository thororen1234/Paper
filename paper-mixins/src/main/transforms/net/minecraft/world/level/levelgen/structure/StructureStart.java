package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureStart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StructureStart/<init>(Structure, ChunkPos, int, PiecesContainer)", """
            // CraftBukkit start
            private static final org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry();
            public org.bukkit.craftbukkit.persistence.DirtyCraftPersistentDataContainer persistentDataContainer = new org.bukkit.craftbukkit.persistence.DirtyCraftPersistentDataContainer(StructureStart.DATA_TYPE_REGISTRY);
            public org.bukkit.event.world.AsyncStructureGenerateEvent.Cause generationEventCause = org.bukkit.event.world.AsyncStructureGenerateEvent.Cause.WORLD_GENERATION;
            // CraftBukkit end

        """);
        source.replace("before StructureStart/placeInChunk(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos)/next", "after StructureStart/placeInChunk(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos)/call postProcess", """
                    // CraftBukkit start
                    // for (StructurePiece next : pieces) {
                    //     if (next.getBoundingBox().intersects(chunkBB)) {
                    //         next.postProcess(level, structureManager, generator, random, chunkBB, chunkPos, referencePos);
                    //     }
                    // }
                    List<StructurePiece> intersectingPieces = pieces.stream().filter(piece -> piece.getBoundingBox().intersects(chunkBB)).toList();
                    if (!intersectingPieces.isEmpty()) {
                        org.bukkit.craftbukkit.util.TransformerLevelAccessor transformerAccessor = new org.bukkit.craftbukkit.util.TransformerLevelAccessor();
                        transformerAccessor.setDelegate(level);
                        transformerAccessor.setStructureTransformer(new org.bukkit.craftbukkit.util.CraftStructureTransformer(this.generationEventCause, level, structureManager, this.structure, chunkBB, chunkPos));
                        for (StructurePiece piece : intersectingPieces) {
                            piece.postProcess(transformerAccessor, structureManager, generator, random, chunkBB, chunkPos, referencePos);
        """);
        source.insert("after StructureStart/placeInChunk(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos)/if [2/2]", """
                        transformerAccessor.getStructureTransformer().discard();
        """);
        source.insert("after StructureStart/placeInChunk(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos)/enhanced_for_loop", """
                    // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("before StructureStart/createTag(StructurePieceSerializationContext, ChunkPos)/call isValid", """
                    // CraftBukkit start - store persistent data in nbt
                    if (!this.persistentDataContainer.isEmpty()) {
                        tag.put("StructureBukkitValues", this.persistentDataContainer.toTagCompound());
                    }
                    // CraftBukkit end
            """);
        } else {
            source.insert("before StructureStart/createTag(StructurePieceSerializationContext, ChunkPos)/call x", """
                    // CraftBukkit start - store persistent data in nbt
                    if (!this.persistentDataContainer.isEmpty()) {
                        tag.put("StructureBukkitValues", this.persistentDataContainer.toTagCompound());
                    }
                    // CraftBukkit end
            """);
        }
    }
}
