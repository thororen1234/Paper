package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServerSettings implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DedicatedServerSettings/<init>(Path)", "tail DedicatedServerSettings/<init>(Path)", """
            // CraftBukkit start
            public DedicatedServerSettings(joptsimple.OptionSet optionset) {
                this.source = ((java.io.File) optionset.valueOf("config")).toPath();
                this.properties = DedicatedServerProperties.fromFile(this.source, optionset);
                // CraftBukkit end
        """);
    }
}
