package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryDataLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head RegistryDataLoader/load(ResourceManager, RegistryAccess, List<RegistryDataLoader.RegistryData<?>>)", "tail RegistryDataLoader/load(ResourceManager, RegistryAccess, List<RegistryDataLoader.RegistryData<?>>)", """
                return load((loader, infoGetter, conversions) -> loader.loadFromResources(resourceManager, infoGetter, conversions), registryManager, entries); // Paper - pass conversions
        """);
        source.replace("head RegistryDataLoader/load(Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>>, ResourceProvider, RegistryAccess, List<RegistryDataLoader.RegistryData<?>>)/block", "tail RegistryDataLoader/load(Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>>, ResourceProvider, RegistryAccess, List<RegistryDataLoader.RegistryData<?>>)", """
                return load((loader, infoGetter, conversions) -> loader.loadFromNetwork(data, factory, infoGetter, conversions), registryManager, entries); // Paper - pass conversions
        """);
        source.replace("RegistryDataLoader/load(RegistryDataLoader.LoadingFunction, RegistryAccess, List<RegistryDataLoader.RegistryData<?>>)/type_cast", """
                final io.papermc.paper.registry.data.util.Conversions conversions = new io.papermc.paper.registry.data.util.Conversions(registryInfoLookup); // Paper - create conversions
                list.forEach(loader -> loadable.apply((RegistryDataLoader.Loader<?>)loader, registryInfoLookup, conversions));
        """);
        source.insert("after RegistryDataLoader/load(RegistryDataLoader.LoadingFunction, RegistryAccess, List<RegistryDataLoader.RegistryData<?>>)/registry", """
                    io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.runFreezeListeners(loader.registry.key(), conversions); // Paper - run pre-freeze listeners
        """);
        source.replace("head RegistryDataLoader/loadElementFromResource(WritableRegistry<E>, Decoder<E>, RegistryOps<JsonElement>, ResourceKey<E>, Resource, RegistrationInfo)", "after RegistryDataLoader/loadElementFromResource(WritableRegistry<E>, Decoder<E>, RegistryOps<JsonElement>, ResourceKey<E>, Resource, RegistrationInfo)/ops", """
                WritableRegistry<E> registry, Decoder<E> decoder, RegistryOps<JsonElement> ops, ResourceKey<E> key, Resource resource, RegistrationInfo entryInfo, io.papermc.paper.registry.data.util.Conversions conversions
        """);
        source.replace("after RegistryDataLoader/loadElementFromResource(WritableRegistry<E>, Decoder<E>, RegistryOps<JsonElement>, ResourceKey<E>, Resource, RegistrationInfo)/object", "after RegistryDataLoader/loadElementFromResource(WritableRegistry<E>, Decoder<E>, RegistryOps<JsonElement>, ResourceKey<E>, Resource, RegistrationInfo)/call register", """
                    io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.registerWithListeners(registry, key, object, entryInfo, conversions); // Paper - register with listeners
        """);
        source.replace("RegistryDataLoader/loadContentsFromManager(ResourceManager, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)/errors", """
                Map<ResourceKey<?>, Exception> errors,
                io.papermc.paper.registry.data.util.Conversions conversions // Paper - pass conversions
        """);
        source.replace("before RegistryDataLoader/loadContentsFromManager(ResourceManager, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)/call loadElementFromResource", "before RegistryDataLoader/loadContentsFromManager(ResourceManager, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)/catch", """
                        loadElementFromResource(registry, elementDecoder, registryOps, resourceKey, resource, registrationInfo, conversions); // Paper - pass conversions
        """);
        source.replace("after RegistryDataLoader/loadContentsFromNetwork(Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>>, ResourceProvider, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)/decoder", "after RegistryDataLoader/loadContentsFromNetwork(Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>>, ResourceProvider, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)/loadingErrors", """
                Map<ResourceKey<?>, Exception> loadingErrors,
                io.papermc.paper.registry.data.util.Conversions conversions // Paper - pass conversions
        """);
        source.replace("after RegistryDataLoader/loadContentsFromNetwork(Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>>, ResourceProvider, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)/resource", "before RegistryDataLoader/loadContentsFromNetwork(Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>>, ResourceProvider, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)/var18", """
                                loadElementFromResource(registry, decoder, registryOps2, resourceKey, resource, NETWORK_REGISTRATION_INFO, conversions); // Paper - pass conversions
        """);
        source.replace("head RegistryDataLoader/Loader", "tail RegistryDataLoader/Loader/loadFromResources(ResourceManager, RegistryOps.RegistryInfoLookup)", """
                public void loadFromResources(ResourceManager resourceManager, RegistryOps.RegistryInfoLookup infoGetter, io.papermc.paper.registry.data.util.Conversions conversions) { // Paper - pass conversions
                    RegistryDataLoader.loadContentsFromManager(resourceManager, infoGetter, this.registry, this.data.elementCodec, this.loadingErrors, conversions); // Paper - pass conversions
        """);
        source.replace("after RegistryDataLoader/Loader/loadFromNetwork(Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>>, ResourceProvider, RegistryOps.RegistryInfoLookup)/factory", "before RegistryDataLoader/Loader/loadFromNetwork(Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>>, ResourceProvider, RegistryOps.RegistryInfoLookup)/block", """
                    RegistryOps.RegistryInfoLookup infoGetter,
                    io.papermc.paper.registry.data.util.Conversions conversions // Paper
        """);
        source.replace("head RegistryDataLoader/Loader/loadFromNetwork(Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>>, ResourceProvider, RegistryOps.RegistryInfoLookup)/block", "tail RegistryDataLoader/Loader/loadFromNetwork(Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>>, ResourceProvider, RegistryOps.RegistryInfoLookup)", """
                    RegistryDataLoader.loadContentsFromNetwork(data, factory, infoGetter, this.registry, this.data.elementCodec, this.loadingErrors, conversions); // Paper - pass conversions
        """);
        source.replace("tail RegistryDataLoader/LoadingFunction/apply(RegistryDataLoader.Loader<?>, RegistryOps.RegistryInfoLookup)", "tail RegistryDataLoader/LoadingFunction", """
                void apply(RegistryDataLoader.Loader<?> loader, RegistryOps.RegistryInfoLookup infoGetter, io.papermc.paper.registry.data.util.Conversions conversions); // Paper - pass conversions
        """);
        source.insert("before RegistryDataLoader/RegistryData/create(Lifecycle, Map<ResourceKey<?>, Exception>)/return", """
                    io.papermc.paper.registry.PaperRegistryAccess.instance().registerRegistry(this.key, writableRegistry); // Paper - initialize API registry
        """);
    }
}
