package io.papermc.paper.transforms.net.minecraft.tags;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TagLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TagLoader/build(Map<ResourceLocation, List<TagLoader.EntryWithSource>>)", "head TagLoader/build(Map<ResourceLocation, List<TagLoader.EntryWithSource>>)", """
            // Paper start - fire tag registrar events
            public Map<ResourceLocation, Collection<T>> build(Map<ResourceLocation, List<TagLoader.EntryWithSource>> tags, @Nullable io.papermc.paper.tag.TagEventConfig<T, ?> eventConfig) {
                tags = io.papermc.paper.tag.PaperTagListenerManager.INSTANCE.firePreFlattenEvent(tags, eventConfig);
                // Paper end - fire tag registrar events
        """);
        source.replace("before TagLoader/build(Map<ResourceLocation, List<TagLoader.EntryWithSource>>)/return", "tail TagLoader/build(Map<ResourceLocation, List<TagLoader.EntryWithSource>>)", """
                return io.papermc.paper.tag.PaperTagListenerManager.INSTANCE.firePostFlattenEvent(map, eventConfig); // Paper - fire tag registrar events
        """);
        source.replace("before TagLoader/loadAndBuild(ResourceManager)", "tail TagLoader/loadAndBuild(ResourceManager)", """
            // Paper start - fire tag registrar events
            public Map<ResourceLocation, Collection<T>> loadAndBuild(ResourceManager manager, @Nullable io.papermc.paper.tag.TagEventConfig<T, ?> eventConfig) {
                return this.build(this.load(manager), eventConfig);
                // Paper end - fire tag registrar events
        """);
    }
}
