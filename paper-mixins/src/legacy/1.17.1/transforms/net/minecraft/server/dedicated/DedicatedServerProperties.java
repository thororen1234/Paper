package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServerProperties implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.19.4 {
            "after DedicatedServerProperties/worldOptions", "before DedicatedServerProperties/<init>(Properties, OptionSet)",
            //?} else {
            /*"after DedicatedServerProperties/worldGenSettings", "before DedicatedServerProperties/<init>(Properties, OptionSet)",
            *///?}
            """

            public final String rconIp; // Paper - Add rcon ip

            // CraftBukkit start
        """);
        source.replace("DedicatedServerProperties/<init>(Properties, OptionSet)/access syncChunkWrites", """
                this.syncChunkWrites = this.get("sync-chunk-writes", true) && Boolean.getBoolean("Paper.enable-sync-chunk-writes"); // Paper - hide behind flag
        """);
        source.insert("tail DedicatedServerProperties/<init>(Properties, OptionSet)", """
                // Paper start - Configurable rcon ip
                final String rconIp = this.getStringRaw("rcon.ip");
                this.rconIp = rconIp == null ? this.serverIp : rconIp;
                // Paper end
        """);
    }
}
