package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryDataLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RegistryDataLoader/loadElementFromResource(WritableRegistry<E>, Decoder<E>, RegistryOps<JsonElement>, ResourceKey<E>, Resource, RegistrationInfo)/registrationInfo", """
                RegistrationInfo registrationInfo,
                io.papermc.paper.registry.data.util.Conversions conversions // Paper - pass conversions
        """);
        source.replace("RegistryDataLoader/loadElementFromResource(WritableRegistry<E>, Decoder<E>, RegistryOps<JsonElement>, ResourceKey<E>, Resource, RegistrationInfo)/use orThrow", """
                    io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.registerWithListeners(registry, resourceKey, orThrow, registrationInfo, conversions); // Paper - register with listeners
        """);
        source.insert("before RegistryDataLoader/loadContentsFromManager(ResourceManager, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)/entry", """
                final io.papermc.paper.registry.data.util.Conversions conversions = new io.papermc.paper.registry.data.util.Conversions(registryInfoLookup); // Paper - create conversions
        """);
        source.replace("RegistryDataLoader/loadContentsFromManager(ResourceManager, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)/use codec", """
                        loadElementFromResource(registry, codec, registryOps, resourceKey, resource, registrationInfo, conversions); // Paper - pass conversions
        """);
        source.replace("before RegistryDataLoader/loadContentsFromManager(ResourceManager, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)/use TagLoader", "tail RegistryDataLoader/loadContentsFromManager(ResourceManager, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)", """
                io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.runFreezeListeners(registry.key(), conversions); // Paper - run pre-freeze listeners
                TagLoader.loadTagsForRegistry(resourceManager, registry, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL); // Paper - tag lifecycle - add cause
        """);
        source.insert("before RegistryDataLoader/loadContentsFromNetwork(Map<ResourceKey<? extends Registry<?>>, RegistryDataLoader.NetworkedRegistryData>, ResourceProvider, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)/access elements", """
                    final io.papermc.paper.registry.data.util.Conversions conversions = new io.papermc.paper.registry.data.util.Conversions(registryInfoLookup); // Paper - create conversions
        """);
        source.replace("RegistryDataLoader/loadContentsFromNetwork(Map<ResourceKey<? extends Registry<?>>, RegistryDataLoader.NetworkedRegistryData>, ResourceProvider, RegistryOps.RegistryInfoLookup, WritableRegistry<E>, Decoder<E>, Map<ResourceKey<?>, Exception>)/use registryOps1", """
                                loadElementFromResource(registry, codec, registryOps1, resourceKey, resourceOrThrow, NETWORK_REGISTRATION_INFO, conversions); // Paper - pass conversions
        """);
        source.insert("before RegistryDataLoader/RegistryData/create(Lifecycle, Map<ResourceKey<?>, Exception>)/return", """
                    io.papermc.paper.registry.PaperRegistryAccess.instance().registerRegistry(this.key, writableRegistry); // Paper - initialize API registry
        """);
    }
}
