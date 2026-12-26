package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenWitchHut implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.14.4 {
        /*source.replace("WorldGenWitchHut/a(GeneratorAccess, Random, StructureBoundingBox, ChunkCoordIntPair)/entitywitch", """
                            EntityWitch entitywitch = EntityTypes.WITCH.create(generatoraccess.getMinecraftWorld()); // Paper
        """);
        *///?}
        source.replace("after WorldGenWitchHut/a(GeneratorAccess, Random, StructureBoundingBox, ChunkCoordIntPair)/call prepare", "after WorldGenWitchHut/a(GeneratorAccess, Random, StructureBoundingBox, ChunkCoordIntPair)/call addEntity", """
                            generatoraccess.addEntity(entitywitch, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
    }
}
