package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkPos implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before ChunkPos/HASH_A",
            //?} else {
            /*"after ChunkPos/z",
            *///?}
            """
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
        source.replace("head ChunkPos/toLong()", "tail ChunkPos/toLong()",
        //? if >= 1.21.4 {
            """
                return this.longKey; // Paper
        """);
        //?} else {
        /*    """
                return longKey; // Paper
        """);
        *///?}
    }
}
