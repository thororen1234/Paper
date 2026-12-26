package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StrongholdPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before StrongholdPieces/PortalRoom/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/call setBlock", "after StrongholdPieces/PortalRoom/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/if [4/4]", """
                            // CraftBukkit start
                            // level.setBlock(worldPos, Blocks.SPAWNER.defaultBlockState(), 2);
                            // if (level.getBlockEntity(worldPos) instanceof SpawnerBlockEntity spawnerBlockEntity) {
                            //     spawnerBlockEntity.setEntityId(EntityType.SILVERFISH, random);
                            // }
                            this.placeCraftSpawner(level, worldPos, org.bukkit.entity.EntityType.SILVERFISH, 2);
                            // CraftBukkit end
        """);
    }
}
