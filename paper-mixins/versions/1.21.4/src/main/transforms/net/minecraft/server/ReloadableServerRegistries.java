package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReloadableServerRegistries implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ReloadableServerRegistries/reload(LayeredRegistryAccess<RegistryLayer>, List<Registry.PendingTags<?>>, ResourceManager, Executor)/list1", """
                final io.papermc.paper.registry.data.util.Conversions conversions = new io.papermc.paper.registry.data.util.Conversions(registryOps.lookupProvider); // Paper
        """);
        source.replace("before ReloadableServerRegistries/reload(LayeredRegistryAccess<RegistryLayer>, List<Registry.PendingTags<?>>, ResourceManager, Executor)/lootDataType", "after ReloadableServerRegistries/reload(LayeredRegistryAccess<RegistryLayer>, List<Registry.PendingTags<?>>, ResourceManager, Executor)/call map", """
                    .map(lootDataType -> scheduleRegistryLoad((LootDataType<?>)lootDataType, registryOps, resourceManager, backgroundExecutor, conversions)) // Paper
        """);
        source.replace("head ReloadableServerRegistries/scheduleRegistryLoad(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)", "after ReloadableServerRegistries/scheduleRegistryLoad(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/ops", """
                LootDataType<T> lootDataType, RegistryOps<JsonElement> ops, ResourceManager resourceManager, Executor backgroundExecutor, io.papermc.paper.registry.data.util.Conversions conversions // Paper
        """);
        source.insert("before ReloadableServerRegistries/scheduleRegistryLoad(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/map", """
                        io.papermc.paper.registry.PaperRegistryAccess.instance().registerReloadableRegistry(lootDataType.registryKey(), writableRegistry); // Paper - register reloadable registry
        """);
        source.replace("before ReloadableServerRegistries/scheduleRegistryLoad(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/object", "after ReloadableServerRegistries/scheduleRegistryLoad(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/type_cast", """
                            (resourceLocation, object) -> io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.registerWithListeners(writableRegistry, // Paper - register with listeners
                                ResourceKey.create(lootDataType.registryKey(), resourceLocation), (T)object, DEFAULT_REGISTRATION_INFO, conversions // Paper - register with listeners
        """);
        source.replace("ReloadableServerRegistries/scheduleRegistryLoad(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/use TagLoader", """
                        TagLoader.loadTagsForRegistry(resourceManager, writableRegistry, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.RELOAD); // Paper - tag life cycle - reload
        """);
    }
}
