package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryDataLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RegistryDataLoader/load(ResourceManager, List<HolderLookup.RegistryLookup<?>>, List<RegistryDataLoader.RegistryData<?>>, Executor)/block", """
                , final io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause cause // Paper - add load cause
        """);
        source.replace("RegistryDataLoader/load(ResourceManager, List<HolderLookup.RegistryLookup<?>>, List<RegistryDataLoader.RegistryData<?>>, Executor)/anonymous/create(RegistryDataLoader.RegistryData<T>, Map<ResourceKey<?>, Exception>)/call stable", """
                        return new ResourceManagerRegistryLoadTask<>(data, Lifecycle.stable(), loadingErrors, resourceManager, cause); // Paper - add load cause
        """);
        if (source.version().equals("26.3")) {
            source.insert("before RegistryDataLoader/createContext(List<HolderLookup.RegistryLookup<?>>, List<RegistryLoadTask<?>>)/anonymous", """
                    // this creates a HolderLookup.Provider to be used exclusively to obtain real instances of values to pre-populate builders
                    // for the Registry Modification API. This concatenates the context registry lookups and the empty registries about to be filled.
                    final HolderLookup.Provider providerForBuilders = HolderLookup.Provider.create(java.util.stream.Stream.concat(contextRegistries.stream(), newRegistriesAndLoaders.stream().map(t -> t.registry))); // Paper - add method to get the value for pre-filling builders in the reg mod API
            """);
            source.insert("after RegistryDataLoader/createContext(List<HolderLookup.RegistryLookup<?>>, List<RegistryLoadTask<?>>)/anonymous/lookup(ResourceKey<? extends Registry<? extends T>>)", """

                        // Paper start - add method to get the value for pre-filling builders in the reg mod API
                        @Override
                        public HolderLookup.Provider lookupForValueCopyViaBuilders() {
                            return providerForBuilders;
                        }
                        // Paper end - add method to get the value for pre-filling builders in the reg mod API
            """);
        } else {
            source.insert("before RegistryDataLoader/createContext(List<HolderLookup.RegistryLookup<?>>, List<RegistryLoadTask<?>>)/anonymous", """
                    // this creates a HolderLookup.Provider to be used exclusively to obtain real instances of values to pre-populate builders
                    // for the Registry Modification API. This concatenates the context registry lookups and the empty registries about to be filled.
                    final HolderLookup.Provider holderLookupProvider = HolderLookup.Provider.create(java.util.stream.Stream.concat(contextRegistries.stream(), newRegistriesAndLoaders.stream().map(t -> t.registry))); // Paper - add method to get the value for pre-filling builders in the reg mod API
            """);
            source.insert("after RegistryDataLoader/createContext(List<HolderLookup.RegistryLookup<?>>, List<RegistryLoadTask<?>>)/anonymous/lookup(ResourceKey<? extends Registry<? extends T>>)", """
                        @Override public HolderLookup.@org.jspecify.annotations.Nullable Provider lookupForValueCopyViaBuilders() {return holderLookupProvider; } // Paper - add method to get the value for pre-filling builders in the reg mod API
            """);
        }
    }
}
