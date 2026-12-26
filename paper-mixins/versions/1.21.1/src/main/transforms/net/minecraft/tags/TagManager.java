package io.papermc.paper.transforms.net.minecraft.tags;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TagManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TagManager/reload(PreparableReloadListener.PreparationBarrier, ResourceManager, ProfilerFiller, ProfilerFiller, Executor, Executor)/registry", """
                    .map(registry -> this.createLoader(manager, prepareExecutor, (RegistryAccess.RegistryEntry<?>)registry, applyExecutor instanceof net.minecraft.server.MinecraftServer ? io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL : io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.RELOAD)) // Paper - add registrar event cause
        """);
        source.insert("before TagManager/createLoader(ResourceManager, Executor, RegistryAccess.RegistryEntry<T>)/block", """
                , io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause cause // Paper - add registrar event cause
        """);
        source.replace("before TagManager/createLoader(ResourceManager, Executor, RegistryAccess.RegistryEntry<T>)/return", "tail TagManager/createLoader(ResourceManager, Executor, RegistryAccess.RegistryEntry<T>)", """
                // Paper start - fire tag registrar events
                final io.papermc.paper.tag.TagEventConfig<Holder<T>, ?> config = io.papermc.paper.tag.PaperTagListenerManager.INSTANCE.createEventConfig(registry, cause);
                return CompletableFuture.supplyAsync(() -> new TagManager.LoadResult<>(resourceKey, tagLoader.loadAndBuild(resourceManager, config)), prepareExecutor);
                // Paper end - fire tag registrar events
        """);
    }
}
