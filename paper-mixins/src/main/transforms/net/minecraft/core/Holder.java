package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Holder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("Holder/Reference/bindTags(Collection<TagKey<T>>)/call copyOf", """
                        this.tags = it.unimi.dsi.fastutil.objects.ReferenceSets.unmodifiable(new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>(tags)); // Paper - use reference set because TagKey are interned
            """);
        } else {
            source.replace("Holder/Reference/bindTags(Collection<TagKey<T>>)/new ReferenceOpenHashSet<>", """
                        this.tags = it.unimi.dsi.fastutil.objects.ReferenceSets.unmodifiable(new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>(tags)); // Paper - make unmodifiable
            """);
        }
    }
}
