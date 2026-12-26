package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use org", """
        import org.bukkit.event.entity.CreatureSpawnEvent;
        """);
        source.replace("EntityType/use Integer [1/7]", """
                    .updateInterval(10) // CraftBukkit - SPIGOT-3729: track area effect clouds
        """);
        source.insert("before EntityType/spawn(ServerLevel, ItemStack, Player, BlockPos, EntitySpawnReason, boolean, boolean)/consumer", """
                // CraftBukkit start
                return this.spawn(level, spawnedFrom, player, pos, reason, shouldOffsetY, shouldOffsetYMore, reason == EntitySpawnReason.DISPENSER ? org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DISPENSE_EGG : org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG); // Paper - use correct spawn reason for dispenser spawn eggs
            }

            @Nullable
            public T spawn(
                ServerLevel level,
                @Nullable ItemStack spawnedFrom,
                @Nullable Player player,
                BlockPos pos,
                EntitySpawnReason reason,
                boolean shouldOffsetY,
                boolean shouldOffsetYMore,
                org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason createSpawnReason
            ) {
                // CraftBukkit end
        """);
        source.replace("before EntityType/spawn(ServerLevel, ItemStack, Player, BlockPos, EntitySpawnReason, boolean, boolean)/return", "tail EntityType/spawn(ServerLevel, ItemStack, Player, BlockPos, EntitySpawnReason, boolean, boolean)", """
                return this.spawn(level, consumer, pos, reason, shouldOffsetY, shouldOffsetYMore, createSpawnReason); // CraftBukkit
        """);
        source.replace("before EntityType/appendCustomEntityStackConfig(Consumer<T>, Level, ItemStack, Player)/entity", "tail EntityType/appendCustomEntityStackConfig(Consumer<T>, Level, ItemStack, Player)", """
                // CraftBukkit start - SPIGOT-5665
                return !customData.isEmpty() ? consumer.andThen(entity -> {
                    try {
                        updateCustomEntityTag(level, player, entity, customData);
                    } catch (Throwable t) {
                        EntityType.LOGGER.warn("Error loading spawn egg NBT", t);
                    }
                }) : consumer;
                // CraftBukkit end
        """);
        source.replace("head EntityType/spawn(ServerLevel, BlockPos, EntitySpawnReason)/block", "tail EntityType/spawn(ServerLevel, BlockPos, EntitySpawnReason)", """
                // CraftBukkit start
                return this.spawn(level, pos, reason, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }
            @Nullable
            public T spawn(ServerLevel level, BlockPos pos, EntitySpawnReason reason, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
                return this.spawn(level, null, pos, reason, false, false, creatureSpawnReason);
                // CraftBukkit End
        """);
        source.insert("before EntityType/spawn(ServerLevel, Consumer<T>, BlockPos, EntitySpawnReason, boolean, boolean)/entity", """
                // CraftBukkit start
                return this.spawn(level, consumer, pos, reason, shouldOffsetY, shouldOffsetYMore, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }
            @Nullable
            public T spawn(ServerLevel level, @Nullable Consumer<T> consumer, BlockPos pos, EntitySpawnReason reason, boolean shouldOffsetY, boolean shouldOffsetYMore, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
                // CraftBukkit end
                // Paper start - PreCreatureSpawnEvent
                com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                    io.papermc.paper.util.MCUtil.toLocation(level, pos),
                    org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(this),
                    creatureSpawnReason
                );
                if (!event.callEvent()) {
                    return null;
                }
                // Paper end - PreCreatureSpawnEvent
        """);
        source.replace("EntityType/spawn(ServerLevel, Consumer<T>, BlockPos, EntitySpawnReason, boolean, boolean)/call addFreshEntityWithPassengers", """
                    // CraftBukkit start
                    level.addFreshEntityWithPassengers(entity, creatureSpawnReason);
                    if (entity.isRemoved()) {
                        return null; // Don't return an entity when CreatureSpawnEvent is canceled
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityType/updateCustomEntityTag(Level, Player, Entity, CustomData)/call loadInto", """
                            // Paper start - filter out protected tags
                            if (player == null || !player.getBukkitEntity().hasPermission("minecraft.nbt.place")) {
                                customData = customData.update((compound) -> {
                                    for (net.minecraft.commands.arguments.NbtPathArgument.NbtPath tag : level.paperConfig().entities.spawning.filteredEntityTagNbtPaths) {
                                        tag.remove(compound);
                                    }
                                });
                            }
                            // Paper end - filter out protected tags
        """);
        source.insert("head EntityType/create(CompoundTag, Level, EntitySpawnReason)", """
                // Paper start - Don't fire sync event during generation
                return create(tag, level, spawnReason, false);
            }
            public static Optional<Entity> create(CompoundTag tag, Level level, EntitySpawnReason spawnReason, boolean generation) {
                // Paper end - Don't fire sync event during generation
        """);
        source.replace("EntityType/create(CompoundTag, Level, EntitySpawnReason)/entity", """
                    // Paper start - Don't fire sync event during generation
                    entity -> {
                        if (generation) entity.generation = true; // Paper - Don't fire sync event during generation
                        entity.load(tag);
                    },
                    // Paper end - Don't fire sync event during generation
        """);
        source.replace("head EntityType/by(CompoundTag)", "tail EntityType/by(CompoundTag)", """
                return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.tryParse(tag.getString("id"))); // Paper - Validate ResourceLocation
        """);
        source.insert("head EntityType/loadEntitiesRecursive(List<? extends Tag>, Level, EntitySpawnReason)/anonymous", """
                    final java.util.Map<EntityType<?>, Integer> loadedEntityCounts = new java.util.HashMap<>(); // Paper - Entity load/save limit per chunk
        """);
        source.insert("before EntityType/loadEntitiesRecursive(List<? extends Tag>, Level, EntitySpawnReason)/anonymous/tryAdvance(Consumer<? super Entity>)/call accept", """
                                // Paper start - Entity load/save limit per chunk
                                final EntityType<?> entityType = entity.getType();
                                final int saveLimit = level.paperConfig().chunks.entityPerChunkSaveLimit.getOrDefault(entityType, -1);
                                if (saveLimit > -1) {
                                    if (this.loadedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                                        return null;
                                    }
                                    this.loadedEntityCounts.merge(entityType, 1, Integer::sum);
                                }
                                // Paper end - Entity load/save limit per chunk
        """);
    }
}
