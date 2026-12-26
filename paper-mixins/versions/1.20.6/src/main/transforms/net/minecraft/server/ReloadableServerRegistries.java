package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReloadableServerRegistries implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ReloadableServerRegistries/scheduleElementParse(LootDataType<T>, RegistryOps<JsonElement>, ResourceManager, Executor)/map", """
                        io.papermc.paper.registry.PaperRegistryAccess.instance().registerReloadableRegistry(type.registryKey(), writableRegistry); // Paper - register reloadable registry
        """);
    }
}
