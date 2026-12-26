package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TagRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail TagRegistry/a(IResourceManager)", """
                // CraftBukkit start
                this.a.version++;
                this.b.version++;
                this.c.version++;
                // CraftBukkit end
        """);
    }
}
