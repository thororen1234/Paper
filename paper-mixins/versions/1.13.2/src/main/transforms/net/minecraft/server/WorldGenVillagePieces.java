package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenVillagePieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldGenVillagePieces/WorldGenVillagePiece/a(GeneratorAccess, StructureBoundingBox, int, int, int, int)/entityzombievillager", """
                                EntityZombieVillager entityzombievillager = EntityTypes.ZOMBIE_VILLAGER.create(generatoraccess.getMinecraftWorld()); // Paper
        """);
        source.replace("after WorldGenVillagePieces/WorldGenVillagePiece/a(GeneratorAccess, StructureBoundingBox, int, int, int, int)/call di", "tail WorldGenVillagePieces/WorldGenVillagePiece/a(GeneratorAccess, StructureBoundingBox, int, int, int, int)/block [5/6]", """
                                generatoraccess.addEntity(entityzombievillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
        source.replace("WorldGenVillagePieces/WorldGenVillagePiece/a(GeneratorAccess, StructureBoundingBox, int, int, int, int)/entityvillager", """
                                EntityVillager entityvillager = EntityTypes.VILLAGER.create(generatoraccess.getMinecraftWorld()); // Paper
        """);
        source.replace("after WorldGenVillagePieces/WorldGenVillagePiece/a(GeneratorAccess, StructureBoundingBox, int, int, int, int)/boolean_literal", "tail WorldGenVillagePieces/WorldGenVillagePiece/a(GeneratorAccess, StructureBoundingBox, int, int, int, int)/block [6/6]", """
                                generatoraccess.addEntity(entityvillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
    }
}
