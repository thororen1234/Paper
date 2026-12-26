package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetworkRegistryLoadTask implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("NetworkRegistryLoadTask/load(RegistryOps.RegistryInfoLookup, Executor)/call stream", """
                        this.registerElements(pendingRegistrations.stream(), null); // Paper - this code is only used on the client
            """);
        } else {
            source.replace("NetworkRegistryLoadTask/load(HolderGetter.Provider, Executor)/call stream", """
                        this.registerElements(pendingRegistrations.stream(), null); // Paper - this code is only used on the client
            """);
        }
    }
}
