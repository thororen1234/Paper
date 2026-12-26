package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.18.2 {
            "after EntityStorage/storeEntities(ChunkEntities<Entity>)/listTag",
            //?} else {
            /*"before EntityStorage/storeEntities(ChunkEntities<Entity>)/entity",
            *///?}
            """
                    final java.util.Map<net.minecraft.world.entity.EntityType<?>, Integer> savedEntityCounts = new java.util.HashMap<>(); // Paper
        """);
        source.insert("after EntityStorage/storeEntities(ChunkEntities<Entity>)/entity", """
                        // Paper start
                        final EntityType<?> entityType = entity.getType();
                        final int saveLimit = this.level.paperConfig.entityPerChunkSaveLimits.getOrDefault(entityType, -1);
                        if (saveLimit > -1) {
                            if (savedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                                return;
                            }
                            savedEntityCounts.merge(entityType, 1, Integer::sum);
                        }
                        // Paper end
        """);
        //? if >= 1.18.2 {
        source.replace("after EntityStorage/upgradeChunkTag(CompoundTag)/i", "tail EntityStorage/upgradeChunkTag(CompoundTag)", """
                return ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.ENTITY_CHUNK, chunkNbt, i, SharedConstants.getCurrentVersion().getWorldVersion()); // Paper - route to new converter system
        """);
        //?} else {
        /*source.replace("before EntityStorage/upgradeChunkTag(CompoundTag)/return", "tail EntityStorage/upgradeChunkTag(CompoundTag)", """
                return ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.ENTITY_CHUNK, chunkTag, i, SharedConstants.getCurrentVersion().getWorldVersion()); // Paper - route to new converter system
        """);
        *///?}
    }
}
