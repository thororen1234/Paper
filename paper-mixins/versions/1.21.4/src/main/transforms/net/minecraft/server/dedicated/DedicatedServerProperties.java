package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServerProperties implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DedicatedServerProperties/onlineMode", """
            public final boolean debug = this.get("debug", false); // CraftBukkit
        """);
        source.replace("DedicatedServerProperties/syncChunkWrites", """
            public final boolean syncChunkWrites = this.get("sync-chunk-writes", true) && Boolean.getBoolean("Paper.enable-sync-chunk-writes"); // Paper - Hide sync chunk writes behind flag
        """);
        source.replace("DedicatedServerProperties/pauseWhenEmptySeconds", """
            public int pauseWhenEmptySeconds = this.get("pause-when-empty-seconds", -1); // Paper - disable tick sleeping by default\s
        """);
        source.insert("after DedicatedServerProperties/acceptsTransfers", """
            public final String rconIp; // Paper - Configurable rcon ip
        """);
        source.replace("before DedicatedServerProperties/<init>(Properties)", "after DedicatedServerProperties/<init>(Properties)/use super", """
            // CraftBukkit start
            public DedicatedServerProperties(Properties properties, joptsimple.OptionSet optionset) {
                super(properties, optionset);
                // CraftBukkit end
        """);
        source.insert("tail DedicatedServerProperties/<init>(Properties)", """
                // Paper start - Configurable rcon ip
                final String rconIp = this.getStringRaw("rcon.ip");
                this.rconIp = rconIp == null ? this.serverIp : rconIp;
                // Paper end - Configurable rcon ip
        """);
        source.replace("before DedicatedServerProperties/fromFile(Path)", "tail DedicatedServerProperties/fromFile(Path)", """
            // CraftBukkit start
            public static DedicatedServerProperties fromFile(Path path, joptsimple.OptionSet optionset) {
                return new DedicatedServerProperties(loadFromFile(path), optionset);
        """);
        source.replace("head DedicatedServerProperties/reload(RegistryAccess, Properties)", "tail DedicatedServerProperties/reload(RegistryAccess, Properties)", """
            public DedicatedServerProperties reload(RegistryAccess registryAccess, Properties properties, joptsimple.OptionSet options) {
                return new DedicatedServerProperties(properties, options);
                // CraftBukkit end
        """);
    }
}
