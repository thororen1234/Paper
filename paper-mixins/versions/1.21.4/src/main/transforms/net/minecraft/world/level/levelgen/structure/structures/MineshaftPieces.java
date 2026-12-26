package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MineshaftPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before MineshaftPieces/MineShaftCorridor/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/call setBlock", "after MineshaftPieces/MineShaftCorridor/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/if [7/10]", """
                                    // CraftBukkit start
                                    // level.setBlock(worldPos, Blocks.SPAWNER.defaultBlockState(), 2);
                                    // if (level.getBlockEntity(worldPos) instanceof SpawnerBlockEntity spawnerBlockEntity) {
                                    //     spawnerBlockEntity.setEntityId(EntityType.CAVE_SPIDER, random);
                                    // }
                                    this.placeCraftSpawner(level, worldPos, org.bukkit.entity.EntityType.CAVE_SPIDER, 2);
                                    // CraftBukkit end
        """);
    }
}
