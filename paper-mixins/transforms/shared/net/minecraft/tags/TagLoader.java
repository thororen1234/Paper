package io.papermc.paper.transforms.net.minecraft.tags;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TagLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TagLoader/build(Map<Identifier, List<TagLoader.EntryWithSource>>)/builders", """
            // Paper start - fire tag registrar events
            public Map<Identifier, List<T>> build(Map<Identifier, List<TagLoader.EntryWithSource>> builders, io.papermc.paper.tag.@Nullable TagEventConfig<T, ?> eventConfig) {
                builders = io.papermc.paper.tag.PaperTagListenerManager.INSTANCE.firePreFlattenEvent(builders, eventConfig);
                // Paper end
        """);
        source.replace("TagLoader/build(Map<Identifier, List<TagLoader.EntryWithSource>>)/return", """
                return io.papermc.paper.tag.PaperTagListenerManager.INSTANCE.firePostFlattenEvent(newTags, eventConfig); // Paper - fire tag registrar events
        """);
        source.replace("TagLoader/loadTagsForExistingRegistries(ResourceManager, RegistryAccess)/call map", """
                // Paper start - tag lifecycle - add cause
                return loadTagsForExistingRegistries(manager, layer, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL);
        """);
        source.replace("before TagLoader/loadTagsForRegistry(ResourceManager, WritableRegistry<T>)", "after TagLoader/loadTagsForRegistry(ResourceManager, WritableRegistry<T>)/call key", """
            public static List<Registry.PendingTags<?>> loadTagsForExistingRegistries(
                final ResourceManager manager, final RegistryAccess layer, final io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause cause
            ) {
                return layer.registries().map(entry -> loadPendingTags(manager, entry.value(), cause)).flatMap(Optional::stream).collect(Collectors.toUnmodifiableList());
                // Paper end - tag lifecycle - add cause
        """);
        source.replace("TagLoader/loadTagsForRegistry(ResourceManager, ResourceKey<? extends Registry<T>>, TagLoader.ElementLookup<Holder<T>>)/lookup", """
                final ResourceManager manager, final ResourceKey<? extends Registry<T>> registryKey, final TagLoader.ElementLookup<Holder<T>> lookup, final WritableRegistry<T> registry, final io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause cause // Paper - tag lifecycle - add registrar event cause
        """);
        source.replace("TagLoader/loadTagsForRegistry(ResourceManager, ResourceKey<? extends Registry<T>>, TagLoader.ElementLookup<Holder<T>>)/call load", """
                return wrapTags(registryKey, loader.build(loader.load(manager), io.papermc.paper.tag.PaperTagListenerManager.INSTANCE.createEventConfig(registry, cause))); // Paper - tag lifecycle
        """);
        source.replace("TagLoader/loadPendingTags(ResourceManager, Registry<T>)/manager", """
            private static <T> Optional<Registry.PendingTags<T>> loadPendingTags(final ResourceManager manager, final Registry<T> registry, final io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause cause) { // Paper - add registrar event cause
        """);
        source.replace("TagLoader/loadPendingTags(ResourceManager, Registry<T>)/call load", """
                TagLoader.LoadResult<T> tags = new TagLoader.LoadResult<>(key, wrapTags(registry.key(), loader.build(loader.load(manager), io.papermc.paper.tag.PaperTagListenerManager.INSTANCE.createEventConfig(registry, cause)))); // Paper - add registrar event cause
        """);
    }
}
