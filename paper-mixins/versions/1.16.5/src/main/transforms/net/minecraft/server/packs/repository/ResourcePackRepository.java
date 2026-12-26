package io.papermc.paper.transforms.net.minecraft.server.packs.repository;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResourcePackRepository implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ResourcePackRepository/c()", """
            public final Collection<ResourcePackLoader> getPacks() { return this.c(); } // Paper - OBFHELPER
        """);
        source.insert("before ResourcePackRepository/e()", """
            public final Collection<ResourcePackLoader> getEnabledPacks() { return this.e(); } // Paper - OBFHELPER
        """);
    }
}
