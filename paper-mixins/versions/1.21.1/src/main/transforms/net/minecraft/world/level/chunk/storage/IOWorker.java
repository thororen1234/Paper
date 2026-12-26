package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IOWorker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after IOWorker/mailbox", "after IOWorker/storage", """
            public final RegionFileStorage storage; // Paper - public
        """);
    }
}
