package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryOps implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head RegistryOps/memoizeLookup(RegistryOps.RegistryInfoLookup)/anonymous", "after RegistryOps/memoizeLookup(RegistryOps.RegistryInfoLookup)/anonymous/lookups", """
                    private final Map<ResourceKey<? extends Registry<?>>, Optional<? extends RegistryOps.RegistryInfo<?>>> lookups = new java.util.concurrent.ConcurrentHashMap<>(); // Paper - fix concurrent access to lookups field
        """);
        source.replace("head RegistryOps/memoizeLookup(RegistryOps.RegistryInfoLookup)/anonymous/lookup(ResourceKey<? extends Registry<? extends T>>)/block", "tail RegistryOps/memoizeLookup(RegistryOps.RegistryInfoLookup)/anonymous/lookup(ResourceKey<? extends Registry<? extends T>>)", """
                        return (Optional<RegistryOps.RegistryInfo<T>>)this.lookups.computeIfAbsent(registryRef, registryInfoGetter::lookup); // Paper - fix concurrent access to lookups field
        """);
    }
}
