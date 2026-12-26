package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServerProperties implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access TimeUnit", """
        import joptsimple.OptionSet; // CraftBukkit
        """);
        source.insert("before DedicatedServerProperties/onlineMode", """
            public final boolean debug = this.getBoolean("debug", false); // CraftBukkit
        """);
        source.replace("before DedicatedServerProperties/<init>(Properties)", "after DedicatedServerProperties/<init>(Properties)/call super", """
            public final String rconIp; // Paper - Add rcon ip

            // CraftBukkit start
            public DedicatedServerProperties(Properties properties, OptionSet optionset) {
                super(properties, optionset);
                // CraftBukkit end
        """);
        source.insert("tail DedicatedServerProperties/<init>(Properties)", """
                // Paper start - Configurable rcon ip
                final String rconIp = this.getSettingIfExists("rcon.ip");
                this.rconIp = rconIp == null ? this.serverIp : rconIp;
                // Paper end
        """);
        source.replace("before DedicatedServerProperties/load(java.nio.file.Path)", "tail DedicatedServerProperties/load(java.nio.file.Path)", """
            // CraftBukkit start
            public static DedicatedServerProperties load(java.nio.file.Path java_nio_file_path, OptionSet optionset) {
                return new DedicatedServerProperties(loadPropertiesFile(java_nio_file_path), optionset);
        """);
        source.replace("head DedicatedServerProperties/reload(Properties)", "tail DedicatedServerProperties/reload(Properties)", """
            protected DedicatedServerProperties reload(Properties properties, OptionSet optionset) {
                return new DedicatedServerProperties(properties, optionset);
                // CraftBukkit end
        """);
    }
}
