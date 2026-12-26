package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedPlayerList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DedicatedPlayerList/<init>(DedicatedServer, IRegistryCustom.Dimension, WorldNBTStorage)/call y", """
                // Paper start - moved from constructor
            }
            @Override
            public void loadAndSaveFiles() {
                // Paper end
        """);
    }
}
