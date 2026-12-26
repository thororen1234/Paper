package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkLevel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "head ChunkLevel", "after ChunkLevel/ENTITY_TICKING_LEVEL",
            //?} else {
            /*"head ChunkLevel", "before ChunkLevel/call getStepTo",
            *///?}
            """
            public static final int FULL_CHUNK_LEVEL = 33;
            public static final int BLOCK_TICKING_LEVEL = 32;
            public static final int ENTITY_TICKING_LEVEL = 31;
        """);
    }
}
