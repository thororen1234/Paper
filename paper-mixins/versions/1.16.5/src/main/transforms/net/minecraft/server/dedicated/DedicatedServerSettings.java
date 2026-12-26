package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServerSettings implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DedicatedServerSettings", """
        // CraftBukkit start
        import java.io.File;
        import joptsimple.OptionSet;
        // CraftBukkit end

        """);
        source.replace("before DedicatedServerSettings/<init>(IRegistryCustom, Path)", "tail DedicatedServerSettings/<init>(IRegistryCustom, Path)", """
            // CraftBukkit start
            public DedicatedServerSettings(IRegistryCustom iregistrycustom, OptionSet optionset) {
                this.path = ((File) optionset.valueOf("config")).toPath();
                this.properties = DedicatedServerProperties.load(iregistrycustom, path, optionset);
                // CraftBukkit end
        """);
    }
}
