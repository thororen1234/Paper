package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenRegistration implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.9.4 {
            "after WorldGenRegistration/WorldGenWitchHut/a(World, Random, StructureBoundingBox)/call D", "after WorldGenRegistration/WorldGenWitchHut/a(World, Random, StructureBoundingBox)/call addEntity",
            //?} else {
            /*"after WorldGenRegistration/WorldGenWitchHut/a(World, Random, StructureBoundingBox)/call E", "after WorldGenRegistration/WorldGenWitchHut/a(World, Random, StructureBoundingBox)/call addEntity",
            *///?}
            """
                                world.addEntity(entitywitch, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
    }
}
