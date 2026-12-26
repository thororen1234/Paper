package io.papermc.paper.transforms.net.minecraft.world.level.biome;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldChunkManagerTheEnd implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use java", """
        import it.unimi.dsi.fastutil.HashCommon; // Paper
        """);
        source.insert("after access MathHelper", """
        import net.minecraft.world.level.ChunkCoordIntPair;
        """);
        source.insert("after WorldChunkManagerTheEnd/m", """
            // Paper start
            private static final class NoiseCache {
                public long[] keys = new long[8192];
                public float[] values = new float[8192];
                public NoiseCache() {
                    java.util.Arrays.fill(keys, Long.MIN_VALUE);
                }
            }
            private static final ThreadLocal<java.util.Map<NoiseGenerator3Handler, NoiseCache>> noiseCache = ThreadLocal.withInitial(java.util.WeakHashMap::new);
            // Paper end
        """);
        source.replace("after WorldChunkManagerTheEnd/a(NoiseGenerator3Handler, int, int)/j1", "after WorldChunkManagerTheEnd/a(NoiseGenerator3Handler, int, int)/f", """
                // Paper start - cast ints to long to avoid integer overflow
                float f = 100.0F - MathHelper.sqrt((long) i * (long) i + (long) j * (long) j) * 8.0F;
                // Paper end
        """);
        source.insert("before WorldChunkManagerTheEnd/a(NoiseGenerator3Handler, int, int)/k1", """
                NoiseCache cache = noiseCache.get().computeIfAbsent(noisegenerator3handler, m -> new NoiseCache()); // Paper
        """);
        source.replace("before WorldChunkManagerTheEnd/a(NoiseGenerator3Handler, int, int)/if", "after WorldChunkManagerTheEnd/a(NoiseGenerator3Handler, int, int)/f1", """
                        // Paper start - Significantly improve end generation performance by using a noise cache
                        long key = ChunkCoordIntPair.pair((int) i2, (int) j2);
                        int index = (int) HashCommon.mix(key) & 8191;
                        float f1 = Float.MIN_VALUE;
                        if (cache.keys[index] == key) {
                            f1 = cache.values[index];
                        } else {
                            if (i2 * i2 + j2 * j2 > 4096L && noisegenerator3handler.a((double) i2, (double) j2) < -0.8999999761581421D) {
                                f1 = (MathHelper.e((float) i2) * 3439.0F + MathHelper.e((float) j2) * 147.0F) % 13.0F + 9.0F;
                            }
                            cache.keys[index] = key;
                            cache.values[index] = f1;
                        }
                        if (f1 != Float.MIN_VALUE) {
                            // Paper end
        """);
    }
}
