package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServerSettings implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """
        // CraftBukkit start
        import java.io.File;
        import joptsimple.OptionSet;
        // CraftBukkit end
        """);
        source.replace("before DedicatedServerSettings/<init>(java.nio.file.Path)", "tail DedicatedServerSettings/<init>(java.nio.file.Path)", """
            // CraftBukkit start
            public DedicatedServerSettings(OptionSet optionset) {
                this.path = ((File) optionset.valueOf("config")).toPath();
                this.properties = DedicatedServerProperties.load(path, optionset);
                // CraftBukkit end
        """);
    }
}
