package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenVillagePieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldGenVillagePieces/WorldGenVillageFarm2/a(NBTTagCompound)/use super", "tail WorldGenVillagePieces/WorldGenVillageFarm2/a(NBTTagCompound)", """
                    nbttagcompound.setInt("CA", Block.REGISTRY.a(this.a));
                    nbttagcompound.setInt("CB", Block.REGISTRY.a(this.b));
                    nbttagcompound.setInt("CC", Block.REGISTRY.a(this.c));
                    nbttagcompound.setInt("CD", Block.REGISTRY.a(this.d));
        """);
        source.replace("after WorldGenVillagePieces/WorldGenVillageFarm/a(NBTTagCompound)/use super", "tail WorldGenVillagePieces/WorldGenVillageFarm/a(NBTTagCompound)", """
                    nbttagcompound.setInt("CA", Block.REGISTRY.a(this.a));
                    nbttagcompound.setInt("CB", Block.REGISTRY.a(this.b));
        """);
        //? if >= 1.12.2 {
        source.replace("after WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/call cW", "tail WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/block [5/6]", """
                                world.addEntity(entityzombievillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
        source.replace("after WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/boolean_literal", "tail WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/block [6/6]",
        //?} else if >= 1.11.2 {
        /*source.replace("after WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/call cS", "tail WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/block [5/6]", """
                                world.addEntity(entityzombievillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
        source.replace("after WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/boolean_literal", "tail WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/block [6/6]",
        *///?} else {
        /*source.replace("after WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/call cQ", "tail WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/block [5/6]", """
                                world.addEntity(entityzombie, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
        source.replace("after WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/call setProfession", "tail WorldGenVillagePieces/WorldGenVillagePiece/a(World, StructureBoundingBox, int, int, int, int)/block [6/6]",
        *///?}
            """
                                world.addEntity(entityvillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
    }
}
