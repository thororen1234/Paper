package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResourceManagerRegistryLoadTask implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ResourceManagerRegistryLoadTask/resourceManager", """
            private final io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause cause; // Paper - add load cause
        """);
        source.insert("before ResourceManagerRegistryLoadTask/<init>(RegistryDataLoader.RegistryData<T>, Lifecycle, Map<ResourceKey<?>, Exception>, ResourceManager)/block", """
                , final io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause cause // Paper - add load cause
        """);
        source.insert("after ResourceManagerRegistryLoadTask/<init>(RegistryDataLoader.RegistryData<T>, Lifecycle, Map<ResourceKey<?>, Exception>, ResourceManager)/use this", """
                this.cause = cause; // Paper - add load cause
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ResourceManagerRegistryLoadTask/load(RegistryOps.RegistryInfoLookup, Executor)/call thenCompose", """
                    final io.papermc.paper.registry.data.util.Conversions conversions = new io.papermc.paper.registry.data.util.Conversions(context); // Paper - create conversions
            """);
            source.replace("ResourceManagerRegistryLoadTask/load(RegistryOps.RegistryInfoLookup, Executor)/call map", """
                                this.registerElements(loadedEntries.entrySet().stream().sorted(Entry.comparingByKey()).map(Entry::getValue), conversions);
                                io.papermc.paper.registry.PaperRegistryAccess.instance().lockReferenceHolders(this.registryKey()); // Paper - lock reference holders
                                io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.runFreezeListeners(this.registryKey(), conversions); // Paper - run pre-freeze listeners
            """);
            source.replace("ResourceManagerRegistryLoadTask/load(RegistryOps.RegistryInfoLookup, Executor)/call loadTagsForRegistry", """
                                Map<TagKey<T>, List<Holder<T>>> pendingTags = TagLoader.loadTagsForRegistry(this.resourceManager, this.registryKey(), tagElementLookup, this.registry, this.cause); // Paper - tag lifecycle - add registry, cause
            """);
        } else {
            source.insert("before ResourceManagerRegistryLoadTask/load(HolderGetter.Provider, Executor)/call thenCompose", """
                    final io.papermc.paper.registry.data.util.Conversions conversions = new io.papermc.paper.registry.data.util.Conversions(context); // Paper - create conversions
            """);
            source.replace("ResourceManagerRegistryLoadTask/load(HolderGetter.Provider, Executor)/call map", """
                                this.registerElements(loadedEntries.entrySet().stream().sorted(Entry.comparingByKey()).map(Entry::getValue), conversions);
                                io.papermc.paper.registry.PaperRegistryAccess.instance().lockReferenceHolders(this.registryKey()); // Paper - lock reference holders
                                io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.runFreezeListeners(this.registryKey(), conversions); // Paper - run pre-freeze listeners
            """);
            source.replace("ResourceManagerRegistryLoadTask/load(HolderGetter.Provider, Executor)/call loadTagsForRegistry", """
                                Map<TagKey<T>, List<Holder<T>>> pendingTags = TagLoader.loadTagsForRegistry(this.resourceManager, this.registryKey(), tagElementLookup, this.registry, this.cause); // Paper - tag lifecycle - add registry, cause
            """);
        }
    }
}
