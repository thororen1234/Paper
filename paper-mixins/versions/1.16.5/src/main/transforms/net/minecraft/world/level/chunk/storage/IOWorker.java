package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IOWorker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after IOWorker/c", "after IOWorker/d", """
            private final RegionFileCache d;public RegionFileCache getRegionFileCache() { return d; } // Paper - OBFHELPER
        """);
        source.replace("before IOWorker/a()/null_literal", "before IOWorker/a()/catch", """
                            return Either.left(null); // Paper - decompile error
        """);
        source.replace("head IOWorker/c()", "tail IOWorker/c()", """
                this.c.a((new PairedQueue.b(IOWorker.Priority.LOW.ordinal(), this::b))); // Paper - decompile error
        """);
        source.replace("after IOWorker/a(ChunkCoordIntPair, IOWorker.a)/call write", "before IOWorker/a(ChunkCoordIntPair, IOWorker.a)/catch", """
                    ioworker_a.b.complete(null); // Paper - decompile fix
        """);
    }
}
