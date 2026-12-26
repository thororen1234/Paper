package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryOps implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head RegistryOps/memoizeLookup(RegistryOps.RegistryInfoLookup)/anonymous", "after RegistryOps/memoizeLookup(RegistryOps.RegistryInfoLookup)/anonymous/lookups", """
                    // The concurrent access occurs on the Netty IO threads when serializing packets.
                    // Thus, it seems it was an oversight of the implementator of this function as there
                    // are typically more than one Netty IO thread.
                    private final Map<ResourceKey<? extends Registry<?>>, Optional<? extends RegistryOps.RegistryInfo<?>>> lookups = new java.util.concurrent.ConcurrentHashMap<>(); // Paper - fix concurrent access to lookups field
        """);
    }
}
