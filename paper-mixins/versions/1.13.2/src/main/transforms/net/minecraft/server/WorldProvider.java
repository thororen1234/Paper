package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldProvider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldProvider/a(int, int)", "tail WorldProvider/a(int, int)", """
                return !this.b.isSpawnChunk(i, j) && !this.b.isForceLoaded(i, j); // Paper - Use spawn chunks check for all worlds
        """);
    }
}
