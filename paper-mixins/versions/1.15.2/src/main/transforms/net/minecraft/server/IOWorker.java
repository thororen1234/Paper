package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IOWorker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after IOWorker/d", "after IOWorker/e", """
            private final RegionFileCache e; public RegionFileCache getRegionFileCache() { return e; } // Paper - OBFHELPER
        """);
        source.replace("IOWorker/a(ChunkCoordIntPair, NBTTagCompound)/call complete", """
                                completablefuture.complete(null); // Paper - Decompile fix
        """);
        source.replace("after IOWorker/a()/object", "after IOWorker/a()/null_literal", """
                            completablefuture.complete(null); // Paper - decompile fix
        """);
        source.replace("after IOWorker/a(ChunkCoordIntPair, IOWorker.a)/call write", "before IOWorker/a(ChunkCoordIntPair, IOWorker.a)/catch", """
                    ioworker_a.b.complete(null); // Paper - decompile fix
        """);
        source.replace("after IOWorker/g()/call close", "before IOWorker/g()/catch", """
                    this.h.complete(null); // Paper - decompile fix
        """);
    }
}
