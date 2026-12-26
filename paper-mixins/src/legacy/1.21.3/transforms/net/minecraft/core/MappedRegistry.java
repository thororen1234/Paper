package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MappedRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before MappedRegistry/map", "after MappedRegistry/registrationInfos", """
            private final Reference2IntMap<T> toId = Util.make(new Reference2IntOpenHashMap<>(2048), map -> map.defaultReturnValue(-1)); // Paper - Perf: Use bigger expected size to reduce collisions
            private final Map<ResourceLocation, Holder.Reference<T>> byLocation = new HashMap<>(2048); // Paper - Perf: Use bigger expected size to reduce collisions
            private final Map<ResourceKey<T>, Holder.Reference<T>> byKey = new HashMap<>(2048); // Paper - Perf: Use bigger expected size to reduce collisions
            private final Map<T, Holder.Reference<T>> byValue = new IdentityHashMap<>(2048); // Paper - Perf: Use bigger expected size to reduce collisions
            private final Map<ResourceKey<T>, RegistrationInfo> registrationInfos = new IdentityHashMap<>(2048); // Paper - Perf: Use bigger expected size to reduce collisions
        """);
        source.insert("before MappedRegistry/<init>(ResourceKey<? extends Registry<T>>, Lifecycle)", """
            // Paper start - fluid method optimisations
            private void injectFluidRegister(
                final ResourceKey<?> resourceKey,
                final T object
            ) {
                if (resourceKey.registryKey() == (Object)net.minecraft.core.registries.Registries.FLUID) {
                    for (final net.minecraft.world.level.material.FluidState possibleState : ((net.minecraft.world.level.material.Fluid)object).getStateDefinition().getPossibleStates()) {
                        ((ca.spottedleaf.moonrise.patches.fluid.FluidFluidState)(Object)possibleState).moonrise$initCaches();
                    }
                }
            }
            // Paper end - fluid method optimisations

        """);
        source.insert("before MappedRegistry/register(ResourceKey<T>, T, RegistrationInfo)/return", """
                    this.injectFluidRegister(key, value); // Paper - fluid method optimisations
        """);
        source.insert("tail MappedRegistry",
        //? if >= 1.21.4 {
            """

            // Paper start
            // used to clear intrusive holders from GameEvent, Item, Block, EntityType, and Fluid from unused instances of those types
            public void clearIntrusiveHolder(final T instance) {
                if (this.unregisteredIntrusiveHolders != null) {
                    this.unregisteredIntrusiveHolders.remove(instance);
                }
            }
            // Paper end
        """);
        //?} else {
        /*    """
            // Paper start
            // used to clear intrusive holders from GameEvent, Item, Block, EntityType, and Fluid from unused instances of those types
            public void clearIntrusiveHolder(final T instance) {
                if (this.unregisteredIntrusiveHolders != null) {
                    this.unregisteredIntrusiveHolders.remove(instance);
                }
            }
            // Paper end
        """);
        *///?}
    }
}
