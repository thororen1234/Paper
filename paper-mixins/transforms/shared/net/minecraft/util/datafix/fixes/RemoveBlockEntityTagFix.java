package io.papermc.paper.transforms.net.minecraft.util.datafix.fixes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoveBlockEntityTagFix implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RemoveBlockEntityTagFix/parameterized_type", """
            public static final org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry(); // Paper - call event on block entity removal
        """);
        source.insert("after RemoveBlockEntityTagFix/createChunkBlockEntityRemover(OpticFinder<String>)/new ArrayList<>", """
                        // Paper start - extract world for removal event
                        // The context is not part of the schema, so we need to grab it ourselves. Do this lazily and once.
                        final java.util.function.Supplier<net.kyori.adventure.key.@org.jspecify.annotations.Nullable Key> dimensionKey = com.google.common.base.Suppliers.memoize(() -> input.write()
                            .flatMap(d -> d.get(ChunkHeightAndBiomeFix.DATAFIXER_CONTEXT_TAG).get("level_identifier").asString())
                            .mapOrElse(net.kyori.adventure.key.Key::key, _ -> null)
                        );
                        // Paper end - extract world for removal event
        """);
        source.insert("after RemoveBlockEntityTagFix/createChunkBlockEntityRemover(OpticFinder<String>)/call add", """
                            // Paper start - call event on block entity removal
                            } else {
                                final net.kyori.adventure.key.Key worldKey = dimensionKey.get();
                                if (worldKey == null) continue;

                                final java.util.Optional<? extends com.mojang.serialization.Dynamic<?>> blockEntityOpt = typedBlockEntity.write().result();
                                if (blockEntityOpt.isEmpty()) continue;

                                final java.util.Optional<Number> x = blockEntityOpt.flatMap(e -> e.get("x").asNumber().result());
                                final java.util.Optional<Number> y = blockEntityOpt.flatMap(e -> e.get("y").asNumber().result());
                                final java.util.Optional<Number> z = blockEntityOpt.flatMap(e -> e.get("z").asNumber().result());
                                if (x.isEmpty() || y.isEmpty() || z.isEmpty()) continue;

                                final org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer container = new org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer(DATA_TYPE_REGISTRY);
                                if (blockEntityOpt.get().get("PublicBukkitValues").orElseEmptyMap().convert(net.minecraft.nbt.NbtOps.INSTANCE).getValue() instanceof final net.minecraft.nbt.CompoundTag compoundTag) {
                                    container.putAll(compoundTag);
                                }
                                new io.papermc.paper.event.server.AsyncServerDataFixerRemoveBlockEntityEvent(
                                    worldKey,
                                    net.kyori.adventure.key.Key.key(blockEntityId),
                                    io.papermc.paper.math.Position.block(x.get().intValue(), y.get().intValue(), z.get().intValue()),
                                    container
                                ).callEvent();
                            // Paper end - call event on block entity removal
        """);
    }
}
