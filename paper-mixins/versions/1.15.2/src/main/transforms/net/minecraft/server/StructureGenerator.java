package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StructureGenerator/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettingsDefault>, BlockPosition, int, boolean)/call b", """
                                        if (!world.getWorldBorder().isChunkInBounds(chunkcoordintpair.x, chunkcoordintpair.z)) { continue; } // Paper
                                        // Paper start - seed based feature search
                                        if (world.paperConfig.seedBasedFeatureSearch) {
                                            BiomeManager biomeManager = world.getBiomeManager().withProvider(chunkgenerator.getWorldChunkManager());
                                            BiomeBase biomeBase = biomeManager.getBiome(new BlockPosition(chunkcoordintpair.getBlockX() + 9, 0, chunkcoordintpair.getBlockZ() + 9));
                                            if (!shouldGenerate(biomeManager, chunkgenerator, seededrandom, chunkcoordintpair.x, chunkcoordintpair.z, biomeBase)) {
                                                continue;
                                            }
                                        }
                                        // Paper end
        """);
        source.replace("after StructureGenerator/a(GeneratorAccess, int, int)/k", "before StructureGenerator/a(GeneratorAccess, int, int)/call a", """
                    IChunkAccess ichunkaccess1 = generatoraccess.getChunkAt(ChunkCoordIntPair.getX(k), ChunkCoordIntPair.getZ(k), ChunkStatus.STRUCTURE_STARTS, false); // CraftBukkit - don't load chunks
        """);
        source.insert("tail StructureGenerator/a(BiomeManager, ChunkGenerator<?>, Random, int, int, BiomeBase)", """
            public boolean shouldGenerate(BiomeManager biomemanager, ChunkGenerator<?> chunkgenerator, Random random, int chunkX, int chunkZ, BiomeBase biomebase) { return a(biomemanager, chunkgenerator, random, chunkX, chunkZ, biomebase); } // Paper - OBFHELPER
        """);
    }
}
