package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetherFortressPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NetherFortressPieces/MonsterThrone/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/call setBlock", "after NetherFortressPieces/MonsterThrone/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/if [3/3]", """
                            // CraftBukkit start
                            // level.setBlock(worldPos, Blocks.SPAWNER.defaultBlockState(), 2);
                            // if (level.getBlockEntity(worldPos) instanceof SpawnerBlockEntity spawnerBlockEntity) {
                            //     spawnerBlockEntity.setEntityId(EntityType.BLAZE, random);
                            // }
                            this.placeCraftSpawner(level, worldPos, org.bukkit.entity.EntityType.BLAZE, 2);
                            // CraftBukkit end
        """);
    }
}
