package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenWitchHut implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldGenWitchHut/a(GeneratorAccessSeed, StructureManager, ChunkGenerator, Random, StructureBoundingBox, ChunkCoordIntPair, BlockPosition)/call prepare", "after WorldGenWitchHut/a(GeneratorAccessSeed, StructureManager, ChunkGenerator, Random, StructureBoundingBox, ChunkCoordIntPair, BlockPosition)/call addAllEntities", """
                            generatoraccessseed.addAllEntities(entitywitch, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
        source.replace("after WorldGenWitchHut/a(WorldAccess, StructureBoundingBox)/call prepare", "after WorldGenWitchHut/a(WorldAccess, StructureBoundingBox)/call addAllEntities", """
                        worldaccess.addAllEntities(entitycat, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
    }
}
