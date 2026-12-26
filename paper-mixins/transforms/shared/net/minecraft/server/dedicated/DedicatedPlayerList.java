package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedPlayerList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DedicatedPlayerList/<init>(DedicatedServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage)/call loadUserBanList", """
                // Paper start - fix converting txt to json file; moved from constructor
            }
            @Override
            public void loadAndSaveFiles() {
                // Paper end - fix converting txt to json file
        """);
    }
}
