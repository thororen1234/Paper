package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Heightmap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Heightmap/chunk", """
            // Paper start - optimise heightmap access
            private static final ThreadLocal<int[]> TEMP_ARRAY = ThreadLocal.withInitial(() -> {
                return new int[16*16];
            });

            // note: as it stands, max block height is currently 4096
            //       this will fit inside char
            //       additionally, for normal worlds (height = 384 or 256) the number of
            //       bytes used in the storage is 296 compared to this (512)
            private final char[] heightmapRaw = new char[16*16];
            // Paper end - optimise heightmap access
        """);
        source.replace("Heightmap/getFirstAvailable(int)/call get", """
                return (int)this.heightmapRaw[index] + this.chunk.getMinY(); // Paper - optimise heightmap access
        """);
        source.replace("Heightmap/setHeight(int, int, int)/call set", """
                // Paper start - optimise heightmap access
                final int index = getIndex(x, z);
                final int value = height - this.chunk.getMinY();
                this.data.set(index, value);
                this.heightmapRaw[index] = (char)value;
                // Paper end - optimise heightmap access
        """);
        source.insert("after Heightmap/setRawData(ChunkAccess, Heightmap.Types, long[])/call arraycopy", """
                    // Paper start - optimise heightmap access
                    final int[] tmp = TEMP_ARRAY.get();
                    this.data.unpack(tmp);
                    for (int i = 0, len = tmp.length; i < len; ++i) {
                        this.heightmapRaw[i] = (char)tmp[i];
                    }
                    // Paper end - optimise heightmap access
        """);
        source.replace("Heightmap/getIndex(int, int)/plus", "        return x | (z << 4); // Paper - optimise heightmap access\n");
    }
}
