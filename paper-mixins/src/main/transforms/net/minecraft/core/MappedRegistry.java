package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MappedRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before MappedRegistry/call make", "after MappedRegistry/registrationInfos", """
            private final Reference2IntMap<T> toId = Util.make(new Reference2IntOpenHashMap<>(2048), t -> t.defaultReturnValue(-1)); // Paper - Perf: Use bigger expected size to reduce collisions
            private final Map<Identifier, Holder.Reference<T>> byLocation = new HashMap<>(2048); // Paper - Perf: Use bigger expected size to reduce collisions
            private final Map<ResourceKey<T>, Holder.Reference<T>> byKey = new HashMap<>(2048); // Paper - Perf: Use bigger expected size to reduce collisions
            private final Map<T, Holder.Reference<T>> byValue = new IdentityHashMap<>(2048); // Paper - Perf: Use bigger expected size to reduce collisions
            private final Map<ResourceKey<T>, RegistrationInfo> registrationInfos = new IdentityHashMap<>(2048); // Paper - Perf: Use bigger expected size to reduce collisions
        """);
        source.insert("after MappedRegistry/unregisteredIntrusiveHolders", """
            // Paper start - support pre-filling in registry mod API
            private final Map<Identifier, T> temporaryUnfrozenMap = new HashMap<>();

            @Override
            public Optional<T> getValueForCopying(final ResourceKey<T> resourceKey) {
                return this.frozen ? this.getOptional(resourceKey) : Optional.ofNullable(this.temporaryUnfrozenMap.get(resourceKey.identifier()));
            }
            // Paper end - support pre-filling in registry mod API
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
                this.temporaryUnfrozenMap.put(key.identifier(), value); // Paper - support pre-filling in registry mod API
                this.injectFluidRegister(key, value); // Paper - fluid method optimisations
        """);
        source.insert("before MappedRegistry/freeze()/call forEach", "        this.temporaryUnfrozenMap.clear(); // Paper - support pre-filling in registry mod API\n");
        source.insert("after MappedRegistry/TagSet", """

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
