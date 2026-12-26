package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HolderLookup implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.4.1")) {
            source.insert("after HolderLookup/Provider/allRegistriesLifecycle()", """

                    // Paper start - add method to get the value for pre-filling builders in the reg mod API
                    @Override
                    default net.minecraft.core.HolderLookup.@org.jspecify.annotations.Nullable Provider lookupForValueCopyViaBuilders() {
                        return this;
                    }
                    // Paper end - add method to get the value for pre-filling builders in the reg mod API
            """);
        }
        source.insert("before HolderLookup/RegistryLookup/key()", """
                Optional<T> getValueForCopying(ResourceKey<T> resourceKey); // Paper - add method to get the value for pre-filling builders in the reg mod API

        """);
        source.insert("before HolderLookup/RegistryLookup/filterElements(Predicate<T>)/anonymous/parent()", """
                        // Paper start - add getValueForCopying
                        @Override
                        public Optional<T> getValueForCopying(final ResourceKey<T> resourceKey) {
                            return this.parent().getValueForCopying(resourceKey).filter(filter);
                        }
                        // Paper end - add getValueForCopying

        """);
        source.insert("before HolderLookup/RegistryLookup/Delegate/key()", """
                    // Paper start - add getValueForCopying
                    @Override
                    default Optional<T> getValueForCopying(ResourceKey<T> resourceKey) {
                        return this.parent().getValueForCopying(resourceKey);
                    }
                    // Paper end - add getValueForCopying

        """);
    }
}
