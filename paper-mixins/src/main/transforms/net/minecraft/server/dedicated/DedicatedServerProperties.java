package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServerProperties implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DedicatedServerProperties/MANAGEMENT_SERVER_TLS_ENABLED_KEY", """
            public final boolean debug = this.get("debug", false); // CraftBukkit
        """);
        source.replace("DedicatedServerProperties/syncChunkWrites", """
            public final boolean syncChunkWrites = this.get("sync-chunk-writes", true) && Boolean.getBoolean("Paper.enable-sync-chunk-writes"); // Paper - Hide sync chunk writes behind flag
        """);
        source.replace("DedicatedServerProperties/pauseWhenEmptySeconds", """
            public final Settings<DedicatedServerProperties>.MutableValue<Integer> pauseWhenEmptySeconds = this.getMutable("pause-when-empty-seconds", -1); // Paper - disable tick sleeping by default
        """);
        source.insert("after DedicatedServerProperties/acceptsTransfers", "    public final String rconIp; // Paper - Configurable rcon ip\n");
        source.replace("before DedicatedServerProperties/<init>(Properties)", "after DedicatedServerProperties/<init>(Properties)/call super", """
            // CraftBukkit start
            public DedicatedServerProperties(final Properties settings, final joptsimple.OptionSet options) {
                super(settings, options);
                // CraftBukkit end
        """);
        source.insert("after DedicatedServerProperties/<init>(Properties)/call getDatapackConfig", """
                // Paper start - Configurable rcon ip
                final String rconIp = this.getStringRaw("rcon.ip");
                this.rconIp = rconIp == null ? this.serverIp : rconIp;
                // Paper end - Configurable rcon ip
        """);
        source.replace("before DedicatedServerProperties/fromFile(Path)", "after DedicatedServerProperties/fromFile(Path)/call loadFromFile", """
            // CraftBukkit start
            public static DedicatedServerProperties fromFile(final Path file, final joptsimple.OptionSet options) {
                return new DedicatedServerProperties(loadFromFile(file), options);
                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("before DedicatedServerProperties/reload(RegistryAccess, Properties)/properties", "after DedicatedServerProperties/reload(RegistryAccess, Properties)/new DedicatedServerProperties", """
                // CraftBukkit start
                public DedicatedServerProperties reload(final RegistryAccess registryAccess, final Properties properties, final joptsimple.OptionSet options) {
                    return new DedicatedServerProperties(properties, options);
                    // CraftBukkit end
            """);
        } else {
            source.replace("before DedicatedServerProperties/reload(HolderGetter.Provider, Properties)/properties", "after DedicatedServerProperties/reload(HolderGetter.Provider, Properties)/new DedicatedServerProperties", """
                // CraftBukkit start
                public DedicatedServerProperties reload(final HolderGetter.Provider registryAccess, final Properties properties, final joptsimple.OptionSet options) {
                    return new DedicatedServerProperties(properties, options);
                    // CraftBukkit end
            """);
        }
    }
}
