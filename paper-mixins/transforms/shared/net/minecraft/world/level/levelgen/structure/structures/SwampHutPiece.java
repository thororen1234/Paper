package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SwampHutPiece implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SwampHutPiece/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/call addFreshEntityWithPassengers", """
                                level.addFreshEntityWithPassengers(witch, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
        source.replace("SwampHutPiece/spawnCat(ServerLevelAccessor, BoundingBox)/call addFreshEntityWithPassengers", """
                            level.addFreshEntityWithPassengers(cat, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
    }
}
