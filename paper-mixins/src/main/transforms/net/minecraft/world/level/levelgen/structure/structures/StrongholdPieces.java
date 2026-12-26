package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StrongholdPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before StrongholdPieces/PortalRoom/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/call setBlock", "after StrongholdPieces/PortalRoom/postProcess(WorldGenLevel, StructureManager, ChunkGenerator, RandomSource, BoundingBox, ChunkPos, BlockPos)/if [4/4]", """
                            // CraftBukkit start
                            // level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), Block.UPDATE_CLIENTS);
                            // if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
                            //     spawner.setEntityId(EntityTypes.SILVERFISH, random);
                            // }
                            this.placeCraftSpawner(level, pos, org.bukkit.entity.EntityType.SILVERFISH, Block.UPDATE_CLIENTS);
                            // CraftBukkit end
        """);
    }
}
