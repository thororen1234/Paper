package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServerSettings implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DedicatedServerSettings/<init>(Path)", "after DedicatedServerSettings/<init>(Path)/call fromFile", """
            // CraftBukkit start
            public DedicatedServerSettings(joptsimple.OptionSet options) {
                this.source = ((java.io.File) options.valueOf("config")).toPath();
                this.properties = DedicatedServerProperties.fromFile(this.source, options);
                // CraftBukkit end
        """);
    }
}
