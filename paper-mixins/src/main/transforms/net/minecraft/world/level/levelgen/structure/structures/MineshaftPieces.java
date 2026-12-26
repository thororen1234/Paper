package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MineshaftPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before MineshaftPieces/MineShaftCorridor/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/call setBlock", "after MineshaftPieces/MineShaftCorridor/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/if [7/10]", """
                                    // CraftBukkit start
                                    // level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), Block.UPDATE_CLIENTS);
                                    // if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
                                    //     spawner.setEntityId(EntityTypes.CAVE_SPIDER, random);
                                    // }
                                    this.placeCraftSpawner(level, pos, org.bukkit.entity.EntityType.CAVE_SPIDER, Block.UPDATE_CLIENTS);
                                    // CraftBukkit end
        """);
    }
}
