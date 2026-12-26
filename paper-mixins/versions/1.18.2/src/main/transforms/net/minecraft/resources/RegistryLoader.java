package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after RegistryLoader/overrideElementFromResources(WritableRegistry<E>, ResourceKey<? extends Registry<E>>, Codec<E>, ResourceKey<E>, DynamicOps<JsonElement>)/not_equal_to", """
                    // Paper start - register in registry due to craftbukkit running this 3 times instead of once
                    if (registryRef == (ResourceKey) Registry.LEVEL_STEM_REGISTRY && dataResult.result().isPresent()) {
                        // OptionalInt.empty() because the LevelStem registry is only loaded from the resource manager, not the InMemory resource access
                        registry.registerOrOverride(java.util.OptionalInt.empty(), entryKey, dataResult.result().get().value(), dataResult.lifecycle());
                    }
                    // Paper end
        """);
        source.replace("head RegistryLoader/readCache(ResourceKey<? extends Registry<E>>)", "after RegistryLoader/readCache(ResourceKey<? extends Registry<E>>)/ref", """
                return (RegistryLoader.ReadCache<E>) this.readCache.computeIfAbsent(registryRef, (ref) -> { // Paper - decompile fix
        """);
    }
}
