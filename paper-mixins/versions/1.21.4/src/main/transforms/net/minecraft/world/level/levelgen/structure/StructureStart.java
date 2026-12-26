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
        source.replace("before StructureStart/placeInChunk(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos)/structurePiece", "after StructureStart/placeInChunk(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos)/use blockPos", """
                    // CraftBukkit start
                    // for (StructurePiece structurePiece : list) {
                    //     if (structurePiece.getBoundingBox().intersects(box)) {
                    //         structurePiece.postProcess(level, structureManager, generator, random, box, chunkPos, blockPos);
                    //     }
                    // }
                    List<StructurePiece> pieces = list.stream().filter(piece -> piece.getBoundingBox().intersects(box)).toList();
                    if (!pieces.isEmpty()) {
                        org.bukkit.craftbukkit.util.TransformerGeneratorAccess transformerAccess = new org.bukkit.craftbukkit.util.TransformerGeneratorAccess();
                        transformerAccess.setHandle(level);
                        transformerAccess.setStructureTransformer(new org.bukkit.craftbukkit.util.CraftStructureTransformer(this.generationEventCause, level, structureManager, this.structure, box, chunkPos));
                        for (StructurePiece piece : pieces) {
                            piece.postProcess(transformerAccess, structureManager, generator, random, box, chunkPos, blockPos);
        """);
        source.insert("tail StructureStart/placeInChunk(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos)/block [3/4]", """
                        transformerAccess.getStructureTransformer().discard();
        """);
        source.insert("after StructureStart/placeInChunk(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos)/enhanced_for_loop", """
                    // CraftBukkit end
        """);
        source.insert("before StructureStart/createTag(StructurePieceSerializationContext, ChunkPos)/if", """
                // CraftBukkit start - store persistent data in nbt
                if (!this.persistentDataContainer.isEmpty()) {
                    compoundTag.put("StructureBukkitValues", this.persistentDataContainer.toTagCompound());
                }
                // CraftBukkit end
        """);
    }
}
