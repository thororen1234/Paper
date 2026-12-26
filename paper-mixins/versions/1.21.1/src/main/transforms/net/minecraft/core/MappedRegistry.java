package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MappedRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after MappedRegistry/byId", "after MappedRegistry/registrationInfos", """
            private final Reference2IntMap<T> toId = Util.make(new Reference2IntOpenHashMap<>(2048), map -> map.defaultReturnValue(-1)); // Paper - Perf: Use bigger expected size to reduce collisions
            private final Map<ResourceLocation, Holder.Reference<T>> byLocation = new HashMap<>(2048); // Paper - Perf: Use bigger expected size to reduce collisions
            private final Map<ResourceKey<T>, Holder.Reference<T>> byKey = new HashMap<>(2048); // Paper - Perf: Use bigger expected size to reduce collisions
            private final Map<T, Holder.Reference<T>> byValue = new IdentityHashMap<>(2048); // Paper - Perf: Use bigger expected size to reduce collisions
            private final Map<ResourceKey<T>, RegistrationInfo> registrationInfos = new IdentityHashMap<>(2048); // Paper - Perf: Use bigger expected size to reduce collisions
        """);
        source.insert("tail MappedRegistry", """
            // Paper start
            // used to clear intrusive holders from GameEvent, Item, Block, EntityType, and Fluid from unused instances of those types
            public void clearIntrusiveHolder(final T instance) {
                if (this.unregisteredIntrusiveHolders != null) {
                    this.unregisteredIntrusiveHolders.remove(instance);
                }
            }
            // Paper end
        """);
    }
}
