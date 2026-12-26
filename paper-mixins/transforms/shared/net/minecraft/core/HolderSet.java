package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HolderSet implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after HolderSet/Named/contents", """
                private @Nullable Set<io.papermc.paper.registry.TypedKey<?>> typedKeys; // Paper - cache typed key set for constant contains calls
        """);
        source.insert("after HolderSet/Named/bind(List<Holder<T>>)/call copyOf", "            this.typedKeys = null; // Paper - reset if tag is re-bound\n");
        source.insert("after HolderSet/Named/canSerializeIn(HolderOwner<T>)", """

                // Paper start - cache typed key set for constant contains calls
                public boolean contains(io.papermc.paper.registry.TypedKey<?> key) {
                    if (this.typedKeys == null) {
                        this.typedKeys = this.contents().stream().map(h -> io.papermc.paper.registry.PaperRegistries.fromNms(h.unwrapKey().orElseThrow())).collect(java.util.stream.Collectors.toUnmodifiableSet());
                    }

                    return this.typedKeys.contains(key);
                }
                // Paper end - cache typed key set for constant contains calls
        """);
    }
}
