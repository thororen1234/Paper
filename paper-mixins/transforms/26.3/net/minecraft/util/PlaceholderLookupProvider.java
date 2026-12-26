package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlaceholderLookupProvider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PlaceholderLookupProvider/createSerializationContext(DynamicOps<V>)/anonymous/lookup(ResourceKey<? extends Registry<? extends T>>)", """

                    // Paper start add method to get the value for pre-filling builders in the reg mod API
                    @Override
                    public HolderLookup.Provider lookupForValueCopyViaBuilders() {
                        return PlaceholderLookupProvider.this.context;
                    }
                    // Paper end - add method to get the value for pre-filling builders in the reg mod API
        """);
    }
}
