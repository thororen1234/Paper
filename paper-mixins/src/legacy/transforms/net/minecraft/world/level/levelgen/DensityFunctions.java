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
        source.replace(
            //? if >= 1.21.3 {
            "DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/f",
            //?} else {
            /*"after DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/l", "after DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/f",
            *///?}
            """
                    float f = 100.0F - Mth.sqrt((long) x * (long) x + (long) z * (long) z) * 8.0F; // Paper - cast ints to long to avoid integer overflow
        """);
        source.insert("before DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/m", """
                    NoiseCache cache = noiseCache.get().computeIfAbsent(sampler, noiseKey -> new NoiseCache()); // Paper - Perf: Optimize end generation
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/if", "after DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/g",
            //?} else {
            /*"after DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/p", "after DensityFunctions/EndIslandDensityFunction/getHeightValue(SimplexNoise, int, int)/g",
            *///?}
            """
                            // Paper start - Perf: Optimize end generation by using a noise cache
                            long key = net.minecraft.world.level.ChunkPos.asLong((int) o, (int) p);
                            int index = (int) it.unimi.dsi.fastutil.HashCommon.mix(key) & 8191;
                            float g = Float.MIN_VALUE;
                            if (cache.keys[index] == key) {
                                g = cache.values[index];
                            } else {
                                if (o * o + p * p > 4096L && sampler.getValue((double)o, (double)p) < -0.9F) {
                                    g = (Mth.abs((float)o) * 3439.0F + Mth.abs((float)p) * 147.0F) % 13.0F + 9.0F;
                                }
                                cache.keys[index] = key;
                                cache.values[index] = g;
                            }
                            if (g != Float.MIN_VALUE) {
                                // Paper end - Perf: Optimize end generation
        """);
    }
}
