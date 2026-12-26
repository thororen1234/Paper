package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenVillagePieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/call c", "after WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/call addEntity", """
                            world.addEntity(entityvillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
    }
}
