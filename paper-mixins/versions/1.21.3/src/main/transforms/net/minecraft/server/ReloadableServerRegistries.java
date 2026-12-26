package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReloadableServerRegistries implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ReloadableServerRegistries/reload(LayeredRegistryAccess<RegistryLayer>, List<Registry.PendingTags<?>>, ResourceManager, Executor)/list2", """
                final io.papermc.paper.registry.data.util.Conversions conversions = new io.papermc.paper.registry.data.util.Conversions(registryOps.lookupProvider); // Paper
        """);
        source.replace("ReloadableServerRegistries/reload(LayeredRegistryAccess<RegistryLayer>, List<Registry.PendingTags<?>>, ResourceManager, Executor)/type", """
                    .map(type -> scheduleRegistryLoad((LootDataType<?>)type, registryOps, resourceManager, prepareExecutor, conversions)) // Paper
        """);
        source.replace("head ReloadableServerRegistries/scheduleRegistryLoad(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)", "after ReloadableServerRegistries/scheduleRegistryLoad(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/ops", """
                LootDataType<T> type, RegistryOps<JsonElement> ops, ResourceManager resourceManager, Executor prepareExecutor, io.papermc.paper.registry.data.util.Conversions conversions // Paper
        """);
        source.insert("before ReloadableServerRegistries/scheduleRegistryLoad(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/map", """
                    io.papermc.paper.registry.PaperRegistryAccess.instance().registerReloadableRegistry(type.registryKey(), writableRegistry); // Paper - register reloadable registry
        """);
        source.replace("before ReloadableServerRegistries/scheduleRegistryLoad(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/id", "after ReloadableServerRegistries/scheduleRegistryLoad(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/use TagLoader", """
                    map.forEach((id, value) -> io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.registerWithListeners(writableRegistry, ResourceKey.create(type.registryKey(), id), value, DEFAULT_REGISTRATION_INFO, conversions)); // Paper - register with listeners
                    TagLoader.loadTagsForRegistry(resourceManager, writableRegistry, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.RELOAD); // Paper - tag life cycle - reload
        """);
    }
}
