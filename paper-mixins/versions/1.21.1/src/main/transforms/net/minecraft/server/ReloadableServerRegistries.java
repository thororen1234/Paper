package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReloadableServerRegistries implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ReloadableServerRegistries/reload(LayeredRegistryAccess<RegistryLayer>, ResourceManager, Executor)/list", """
                final io.papermc.paper.registry.data.util.Conversions conversions = new io.papermc.paper.registry.data.util.Conversions(registryOps.lookupProvider); // Paper
        """);
        source.replace("ReloadableServerRegistries/reload(LayeredRegistryAccess<RegistryLayer>, ResourceManager, Executor)/type", """
                    .map(type -> scheduleElementParse((LootDataType<?>)type, registryOps, resourceManager, prepareExecutor, conversions)) // Paper
        """);
        source.replace("head ReloadableServerRegistries/scheduleElementParse(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)", "after ReloadableServerRegistries/scheduleElementParse(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/ops", """
                LootDataType<T> type, RegistryOps<JsonElement> ops, ResourceManager resourceManager, Executor prepareExecutor, io.papermc.paper.registry.data.util.Conversions conversions // Paper
        """);
        source.insert("before ReloadableServerRegistries/scheduleElementParse(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/map", """
                        io.papermc.paper.registry.PaperRegistryAccess.instance().registerReloadableRegistry(type.registryKey(), writableRegistry); // Paper - register reloadable registry
        """);
        source.replace("after ReloadableServerRegistries/scheduleElementParse(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/id", "after ReloadableServerRegistries/scheduleElementParse(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/value", """
                                    .ifPresent(value -> io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.registerWithListeners(writableRegistry, ResourceKey.create(type.registryKey(), id), value, DEFAULT_REGISTRATION_INFO, conversions)) // Paper - register with listeners
        """);
    }
}
