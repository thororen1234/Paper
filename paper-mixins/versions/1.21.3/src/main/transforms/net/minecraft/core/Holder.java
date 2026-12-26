package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Holder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Holder/Reference/bindTags(Collection<TagKey<T>>)", "tail Holder/Reference/bindTags(Collection<TagKey<T>>)", """
                    this.tags = java.util.Collections.unmodifiableSet(new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>(tags)); // Paper
        """);
    }
}
