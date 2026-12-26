package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServerProperties implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DedicatedServerProperties", """
        // CraftBukkit start
        import joptsimple.OptionSet;
        import net.minecraft.server.dedicated.PropertyManager.EditableProperty;
        // CraftBukkit end

        """);
        source.insert("before DedicatedServerProperties/onlineMode", """
            public final boolean debug = this.getBoolean("debug", false); // CraftBukkit
        """);
        source.replace("before DedicatedServerProperties/<init>(Properties, IRegistryCustom)", "after DedicatedServerProperties/<init>(Properties, IRegistryCustom)/call super", """
            public final String rconIp; // Paper - Add rcon ip

            // CraftBukkit start
            public DedicatedServerProperties(Properties properties, IRegistryCustom iregistrycustom, OptionSet optionset) {
                super(properties, optionset);
                // CraftBukkit end
        """);
        source.replace("DedicatedServerProperties/<init>(Properties, IRegistryCustom)/access syncChunkWrites", """
                this.syncChunkWrites = this.getBoolean("sync-chunk-writes", true) && Boolean.getBoolean("Paper.enable-sync-chunk-writes"); // Paper - hide behind flag
        """);
        source.insert("after DedicatedServerProperties/<init>(Properties, IRegistryCustom)/access whiteList", """
                // Paper start - Configurable rcon ip
                final String rconIp = this.getSettingIfExists("rcon.ip");
                this.rconIp = rconIp == null ? this.serverIp : rconIp;
                // Paper end
        """);
        source.replace("before DedicatedServerProperties/load(IRegistryCustom, Path)", "tail DedicatedServerProperties/load(IRegistryCustom, Path)", """
            // CraftBukkit start
            public static DedicatedServerProperties load(IRegistryCustom iregistrycustom, Path path, OptionSet optionset) {
                return new DedicatedServerProperties(loadPropertiesFile(path), iregistrycustom, optionset);
        """);
        source.replace("head DedicatedServerProperties/reload(IRegistryCustom, Properties)", "tail DedicatedServerProperties/reload(IRegistryCustom, Properties)", """
            protected DedicatedServerProperties reload(IRegistryCustom iregistrycustom, Properties properties, OptionSet optionset) {
                return new DedicatedServerProperties(properties, iregistrycustom, optionset);
                // CraftBukkit end
        """);
    }
}
