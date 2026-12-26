package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServerProperties implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.20.6 {
            "after DedicatedServerProperties/acceptsTransfers", "before DedicatedServerProperties/<init>(Properties, OptionSet)",
            //?} else {
            /*"after DedicatedServerProperties/worldOptions", "before DedicatedServerProperties/<init>(Properties, OptionSet)",
            *///?}
            """

            public final String rconIp; // Paper - Configurable rcon ip

            // CraftBukkit start
        """);
        source.replace("DedicatedServerProperties/<init>(Properties, OptionSet)/access syncChunkWrites", """
                this.syncChunkWrites = this.get("sync-chunk-writes", true) && Boolean.getBoolean("Paper.enable-sync-chunk-writes"); // Paper - Hide sync chunk writes behind flag
        """);
        //? if >= 1.21.3 {
        source.replace("DedicatedServerProperties/<init>(Properties, OptionSet)/access pauseWhenEmptySeconds", """
                this.pauseWhenEmptySeconds = this.get("pause-when-empty-seconds", -1); // Paper - disable tick sleeping by default
        """);
        //?}
        source.insert("tail DedicatedServerProperties/<init>(Properties, OptionSet)", """
                // Paper start - Configurable rcon ip
                final String rconIp = this.getStringRaw("rcon.ip");
                this.rconIp = rconIp == null ? this.serverIp : rconIp;
                // Paper end - Configurable rcon ip
        """);
    }
}
