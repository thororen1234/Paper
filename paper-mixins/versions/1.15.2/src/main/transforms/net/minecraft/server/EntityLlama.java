package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLlama implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityLlama/fd()", """
            public boolean inCaravan() { return this.fd(); } // Paper - OBFHELPER
        """);
    }
}
