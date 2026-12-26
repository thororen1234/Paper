package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MappedRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after MappedRegistry/byId", "after MappedRegistry/toId", """
            private final it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap<T> toId = new it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap<T>(2048);// Paper - use bigger expected size to reduce collisions and direct intent for FastUtil to be identity map
        """);
        source.replace("after MappedRegistry/<init>(ResourceKey<? extends Registry<T>>, Lifecycle)/int_literal", "after MappedRegistry/<init>(ResourceKey<? extends Registry<T>>, Lifecycle)/call newIdentityHashMap", """
                this.storage = HashBiMap.create(2048); // Paper - use bigger expected size to reduce collisions
                this.keyStorage = HashBiMap.create(2048); // Paper - use bigger expected size to reduce collisions
                this.lifecycles = new java.util.IdentityHashMap<>(2048); // Paper - use bigger expected size to reduce collisions
        """);
    }
}
