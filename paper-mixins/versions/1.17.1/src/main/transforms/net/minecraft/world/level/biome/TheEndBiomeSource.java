package io.papermc.paper.transforms.net.minecraft.world.level.biome;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TheEndBiomeSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TheEndBiomeSource/barrens", """
            // Paper start
            private static final class NoiseCache {
                public long[] keys = new long[8192];
                public float[] values = new float[8192];
                public NoiseCache() {
                    java.util.Arrays.fill(keys, Long.MIN_VALUE);
                }
            }
            private static final ThreadLocal<java.util.Map<SimplexNoise, NoiseCache>> noiseCache = ThreadLocal.withInitial(java.util.WeakHashMap::new);
            // Paper end
        """);
        source.replace("after TheEndBiomeSource/getHeightValue(SimplexNoise, int, int)/n", "after TheEndBiomeSource/getHeightValue(SimplexNoise, int, int)/f", """
                float f = 100.0F - Mth.sqrt((long) i * (long) i + (long) j * (long) j) * 8.0F; // Paper - cast ints to long to avoid integer overflow
        """);
        source.insert("before TheEndBiomeSource/getHeightValue(SimplexNoise, int, int)/o", """
                NoiseCache cache = noiseCache.get().computeIfAbsent(simplexNoise, noiseKey -> new NoiseCache()); // Paper
        """);
        source.replace("after TheEndBiomeSource/getHeightValue(SimplexNoise, int, int)/r", "after TheEndBiomeSource/getHeightValue(SimplexNoise, int, int)/g", """
                        // Paper start - Significantly improve end generation performance by using a noise cache
                        long key = net.minecraft.world.level.ChunkPos.asLong((int) q, (int) r);
                        int index = (int) it.unimi.dsi.fastutil.HashCommon.mix(key) & 8191;
                        float g = Float.MIN_VALUE;
                        if (cache.keys[index] == key) {
                            g = cache.values[index];
                        } else {
                            if (q * q + r * r > 4096L && simplexNoise.getValue((double)q, (double)r) < (double)-0.9F) {
                                g = (Mth.abs((float) q) * 3439.0F + Mth.abs((float) r) * 147.0F) % 13.0F + 9.0F;
                            }
                            cache.keys[index] = key;
                            cache.values[index] = g;
                        }
                        if (g != Float.MIN_VALUE) {
                            // Paper end
        """);
    }
}
