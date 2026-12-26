package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetherFortressPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NetherFortressPieces/MonsterThrone/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/call setBlock", "after NetherFortressPieces/MonsterThrone/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/if [3/3]", """
                            // CraftBukkit start
                            // level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), Block.UPDATE_CLIENTS);
                            // if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
                            //     spawner.setEntityId(EntityTypes.BLAZE, random);
                            // }
                            this.placeCraftSpawner(level, pos, org.bukkit.entity.EntityType.BLAZE, Block.UPDATE_CLIENTS);
                            // CraftBukkit end
        """);
    }
}
