package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DensityFunctions implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DensityFunctions/EndIslandDensityFunction/islandNoise", """
                // Paper start - Perf: Optimize end generation
                private static final class NoiseCache {
                    public long[] keys = new long[8192];
                    public float[] values = new float[8192];
                    public NoiseCache() {
                        java.util.Arrays.fill(keys, Long.MIN_VALUE);
                    }
                }
                private static final ThreadLocal<java.util.Map<SimplexNoise, NoiseCache>> noiseCache = ThreadLocal.withInitial(java.util.WeakHashMap::new);
                // Paper end - Perf: Optimize end generation
        """);
        source.replace("DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/f", """
                    float f = 100.0F - Mth.sqrt((long)x * (long)x + (long)z * (long)z) * 8.0F; // Paper - cast ints to long to avoid integer overflow
        """);
        source.insert("before DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/i4", """
                    NoiseCache cache = noiseCache.get().computeIfAbsent(noise, noiseKey -> new NoiseCache()); // Paper - Perf: Optimize end generation
        """);
        source.replace("before DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/l", "after DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/l1", """
                            long l = i + i4; final int chunkX = (int) l; // Paper - OBFHELPER
                            long l1 = i1 + i5; final int chunkZ = (int) l1; // Paper - OBFHELPER
                            // Paper start - Perf: Optimize end generation by using a noise cache
                            final long chunkKey = net.minecraft.world.level.ChunkPos.asLong(chunkX, chunkZ);
                            final int cacheIndex = (int) it.unimi.dsi.fastutil.HashCommon.mix(chunkKey) & 8191;
                            float f1 = Float.MIN_VALUE; // noise value
                            if (cache.keys[cacheIndex] == chunkKey) {
                                // Use cache
                                f1 = cache.values[cacheIndex];
                            } else {
                                // Vanilla function
        """);
        source.replace("DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/f1", """
                                f1 = (Mth.abs((float)l) * 3439.0F + Mth.abs((float)l1) * 147.0F) % 13.0F + 9.0F;
                            }
                                cache.keys[cacheIndex] = chunkKey;
                                cache.values[cacheIndex] = f1;
                            }
                            if (f1 != Float.MIN_VALUE) {
                                // Paper end - Perf: Optimize end generation
        """);
    }
}
