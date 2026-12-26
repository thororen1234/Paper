package io.papermc.paper.transforms.net.minecraft.tags;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TagLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TagLoader/build(Map<ResourceLocation, List<TagLoader.EntryWithSource>>)", "after TagLoader/build(Map<ResourceLocation, List<TagLoader.EntryWithSource>>)/tags", """
            // Paper start - fire tag registrar events
            public Map<ResourceLocation, List<T>> build(Map<ResourceLocation, List<TagLoader.EntryWithSource>> tags, @Nullable io.papermc.paper.tag.TagEventConfig<T, ?> eventConfig) {
                tags = io.papermc.paper.tag.PaperTagListenerManager.INSTANCE.firePreFlattenEvent(tags, eventConfig);
            // Paper end - fire tag registrar event
        """);
        source.replace("before TagLoader/build(Map<ResourceLocation, List<TagLoader.EntryWithSource>>)/return", "tail TagLoader/build(Map<ResourceLocation, List<TagLoader.EntryWithSource>>)", """
                return io.papermc.paper.tag.PaperTagListenerManager.INSTANCE.firePostFlattenEvent(map, eventConfig); // Paper - fire tag registrar events
        """);
        source.insert("head TagLoader/loadTagsForExistingRegistries(ResourceManager, RegistryAccess)", """
            // Paper start - tag lifecycle - add cause
                return loadTagsForExistingRegistries(resourceManager, registryManager, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL);
            }
            public static List<Registry.PendingTags<?>> loadTagsForExistingRegistries(ResourceManager resourceManager, RegistryAccess registryManager, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause cause) {
            // Paper end - tag lifecycle - add cause
        """);
        source.replace("before TagLoader/loadTagsForExistingRegistries(ResourceManager, RegistryAccess)/registry", "after TagLoader/loadTagsForExistingRegistries(ResourceManager, RegistryAccess)/call map", """
                    .map(registry -> loadPendingTags(resourceManager, registry.value(), cause)) // Paper - tag lifecycle - add cause
        """);
        source.insert("head TagLoader/loadTagsForRegistry(ResourceManager, WritableRegistry<T>)", """
            // Paper start - tag lifecycle - add registrar event cause
                loadTagsForRegistry(resourceManager, registry, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL);
            }
            public static <T> void loadTagsForRegistry(ResourceManager resourceManager, WritableRegistry<T> registry, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause cause) {
            // Paper end - tag lifecycle - add registrar event cause
        """);
        source.replace("before TagLoader/loadTagsForRegistry(ResourceManager, WritableRegistry<T>)/id", "tail TagLoader/loadTagsForRegistry(ResourceManager, WritableRegistry<T>)", """
                tagLoader.build(tagLoader.load(resourceManager), io.papermc.paper.tag.PaperTagListenerManager.INSTANCE.createEventConfig(registry, cause)).forEach((id, entries) -> registry.bindTag(TagKey.create(resourceKey, id), (List<Holder<T>>)entries)); // Paper - tag lifecycle - add registrar event cause
        """);
        source.replace("before TagLoader/loadPendingTags(ResourceManager, Registry<T>)", "after TagLoader/loadPendingTags(ResourceManager, Registry<T>)/registry", """
            private static <T> Optional<Registry.PendingTags<T>> loadPendingTags(ResourceManager resourceManager, Registry<T> registry, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause cause) { // Paper - add registrar event cause
        """);
        source.replace("TagLoader/loadPendingTags(ResourceManager, Registry<T>)/call load", """
                TagLoader.LoadResult<T> loadResult = new TagLoader.LoadResult<>(resourceKey, wrapTags(registry.key(), tagLoader.build(tagLoader.load(resourceManager), io.papermc.paper.tag.PaperTagListenerManager.INSTANCE.createEventConfig(registry, cause)))); // Paper - add registrar event cause
        """);
    }
}
