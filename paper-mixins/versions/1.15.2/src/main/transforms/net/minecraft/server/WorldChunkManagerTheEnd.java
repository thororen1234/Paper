package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldChunkManagerTheEnd implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldChunkManagerTheEnd/a(int, int)/j1", "after WorldChunkManagerTheEnd/a(int, int)/f", """
                // Paper start - cast ints to long to avoid integer overflow
                float f = 100.0F - MathHelper.sqrt((long) i * (long) i + (long) j * (long) j) * 8.0F;
                // Paper end
        """);
    }
}
