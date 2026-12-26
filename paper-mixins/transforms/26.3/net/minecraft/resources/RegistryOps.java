package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryOps implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after RegistryOps/HolderLookupAdapter/hashCode()", """

                // Paper start - add method to get the value for pre-filling builders in the reg mod API
                @Override
                public HolderLookup.Provider lookupForValueCopyViaBuilders() {
                    return this.lookupProvider;
                }
                // Paper end - add method to get the value for pre-filling builders in the reg mod API
        """);
        source.insert("after RegistryOps/RegistryInfoLookup/lookup(ResourceKey<? extends Registry<? extends T>>)", """

                HolderLookup.Provider lookupForValueCopyViaBuilders(); // Paper - add method to get the value for pre-filling builders in the reg mod API
        """);
    }
}
