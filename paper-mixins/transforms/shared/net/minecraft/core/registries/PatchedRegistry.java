package io.papermc.paper.transforms.net.minecraft.core.registries;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PatchedRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PatchedRegistry/key()", """
            // Paper start - add getValueForCopying method
            @Override
            public Optional<T> getValueForCopying(final ResourceKey<T> resourceKey) {
                return this.get(resourceKey).map(Holder.Reference::value);
            }
            // Paper end - add getValueForCopying method

        """);
    }
}
