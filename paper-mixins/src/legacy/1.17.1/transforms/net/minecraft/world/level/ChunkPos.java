package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkPos implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChunkPos/z", """
            public final long longKey; // Paper
        """);
        source.insert("tail ChunkPos/<init>(int, int)", """
                this.longKey = asLong(this.x, this.z); // Paper
        """);
        source.insert("tail ChunkPos/<init>(BlockPos)", """
                this.longKey = asLong(this.x, this.z); // Paper
        """);
        source.insert("tail ChunkPos/<init>(long)", """
                this.longKey = asLong(this.x, this.z); // Paper
        """);
        source.replace("head ChunkPos/toLong()", "tail ChunkPos/toLong()", """
                return longKey; // Paper
        """);
        source.replace("before ChunkPos/asLong(int, int)", "head ChunkPos/asLong(int, int)", """
                public static long asLong(int chunkX, int chunkZ) {
        """);
        //? if < 1.19.4 {
        /*source.replace("head ChunkPos/asLong(BlockPos)", "tail ChunkPos/asLong(BlockPos)", """
                return (((long)pos.getX() >> 4) & 4294967295L) | ((((long)pos.getZ() >> 4) & 4294967295L) << 32); // Paper - inline
        """);
        *///?}
    }
}
