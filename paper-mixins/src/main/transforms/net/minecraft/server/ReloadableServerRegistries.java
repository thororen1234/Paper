package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReloadableServerRegistries implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ReloadableServerRegistries/reload(LayeredRegistryAccess<RegistryLayer>, List<Registry.PendingTags<?>>, ResourceManager, Executor)/block", """
                , final io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause cause // Paper - tag lifecycle - add registrar event cause
        """);
        source.replace("ReloadableServerRegistries/reload(LayeredRegistryAccess<RegistryLayer>, List<Registry.PendingTags<?>>, ResourceManager, Executor)/call load", """
                return RegistryDataLoader.load(manager, contextRegistriesWithTags, RegistryDataLoader.RELOADABLE_REGISTRIES, executor, cause) // Paper - tag lifecycle - add registrar event cause
        """);
    }
}
