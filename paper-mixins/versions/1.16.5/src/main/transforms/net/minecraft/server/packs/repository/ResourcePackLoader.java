package io.papermc.paper.transforms.net.minecraft.server.packs.repository;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResourcePackLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ResourcePackLoader/c()", """
            public final EnumResourcePackVersion getVersion() { return this.c(); } // Paper - OBFHELPER
        """);
        source.insert("before ResourcePackLoader/e()", """
            public final String getName() { return this.e(); } // Paper - OBFHELPER
        """);
    }
}
