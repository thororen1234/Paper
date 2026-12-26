package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MappedRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after MappedRegistry/byId", "after MappedRegistry/lifecycles", """
            private final it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap<T> toId = new it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap<T>(2048);// Paper - use bigger expected size to reduce collisions and direct intent for FastUtil to be identity map
            private final Map<ResourceLocation, Holder.Reference<T>> byLocation = new HashMap<>(2048); // Paper - use bigger expected size to reduce collisions
            private final Map<ResourceKey<T>, Holder.Reference<T>> byKey = new HashMap<>(2048); // Paper - use bigger expected size to reduce collisions
            private final Map<T, Holder.Reference<T>> byValue = new IdentityHashMap<>(2048); // Paper - use bigger expected size to reduce collisions
            private final Map<T, Lifecycle> lifecycles = new IdentityHashMap<>(2048); // Paper - use bigger expected size to reduce collisions
        """);
        source.insert(
            //? if >= 1.19.4 {
            "head MappedRegistry/<init>(ResourceKey<? extends Registry<T>>, Lifecycle, boolean)",
            //?} else {
            /*"tail MappedRegistry/<init>(ResourceKey<? extends Registry<T>>, Lifecycle, Function<T, Holder.Reference<T>>)",
            *///?}
            """
                this.toId.defaultReturnValue(-1); // Paper
        """);
    }
}
