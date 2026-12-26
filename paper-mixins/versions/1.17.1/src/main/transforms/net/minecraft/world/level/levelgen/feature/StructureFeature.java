package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureFeature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StructureFeature/getNearestGeneratedFeature(LevelReader, StructureFeatureManager, BlockPos, int, boolean, long, StructureFeatureConfiguration)/bl3", """
                                if (!world.getWorldBorder().isChunkInBounds(chunkPos.x, chunkPos.z)) { continue; } // Paper
        """);
        source.replace("StructureFeature/getNearestGeneratedFeature(LevelReader, StructureFeatureManager, BlockPos, int, boolean, long, StructureFeatureConfiguration)/chunkAccess", """
                                    // Paper start - seed based feature search
                                    ChunkAccess chunkAccess = null;
                                    if (structureAccessor.getWorld().paperConfig.seedBasedFeatureSearch) {
                                        Biome biomeBase = structureAccessor.getWorld().getBiomeManager().getBiome(new BlockPos(chunkPos.getMinBlockX() + 9, 0, chunkPos.getMinBlockZ() + 9));
                                        if (!biomeBase.getGenerationSettings().isValidStart(this)) {
                                            continue;
                                        }
                                        if (!structureAccessor.getWorld().paperConfig.seedBasedFeatureSearchLoadsChunks) {
                                            chunkAccess = structureAccessor.getWorld().getChunkIfLoaded(chunkPos.x, chunkPos.z);
                                            if (chunkAccess == null) {
                                                return chunkPos.getWorldPosition().offset(8, searchStartPos.getY(), 8);
                                            }
                                        }
                                    }
                                    if (chunkAccess == null) {
                                        chunkAccess = world.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.STRUCTURE_STARTS);
                                    }
                                    // Paper end
        """);
    }
}
