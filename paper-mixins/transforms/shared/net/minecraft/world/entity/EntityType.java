package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityType/call getLogger", """
            private static final boolean DEBUG_ENTITIES_WITH_INVALID_IDS = Boolean.getBoolean("paper.debugEntitiesWithInvalidIds"); // Paper - Add logging for debugging entity tags with invalid ids
        """);
        source.insert("before EntityType/spawn(ServerLevel, ItemStack, LivingEntity, BlockPos, EntitySpawnReason, boolean, boolean)/postSpawnConfig", """
                // CraftBukkit start
                return this.spawn(level, itemStack, user, spawnPos, spawnReason, tryMoveDown, movedUp, spawnReason == EntitySpawnReason.DISPENSER ? org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DISPENSE_EGG : org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG); // Paper - use correct spawn reason for dispenser spawn eggs
            }

            @Nullable
            public T spawn(
                final ServerLevel level,
                final @Nullable ItemStack itemStack,
                final @Nullable LivingEntity user,
                final BlockPos spawnPos,
                final EntitySpawnReason spawnReason,
                final boolean tryMoveDown,
                final boolean movedUp,
                final org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason createSpawnReason
            ) {
                // CraftBukkit end
        """);
        source.replace("EntityType/spawn(ServerLevel, ItemStack, LivingEntity, BlockPos, EntitySpawnReason, boolean, boolean)/call createDefaultStackConfig", """
                    // Paper start - Override spawnReason with createSpawnReason if not Paper.SpawnReason it's used to avoid bad fallback reason behavior
                    TypedEntityData<EntityType<?>> typedEntityData = itemStack.get(DataComponents.ENTITY_DATA);
                    if (typedEntityData != null && !typedEntityData.contains("Paper.SpawnReason")) {
                        postSpawnConfig = appendCustomEntityStackConfig(appendComponentsConfig(entity -> entity.spawnReason = createSpawnReason, itemStack), level, itemStack, user);
                    } else {
                        postSpawnConfig = createDefaultStackConfig(level, itemStack, user);
                    }
                    // Paper end - Override spawnReason with createSpawnReason if not Paper.SpawnReason it's used to avoid bad fallback reason behavior
        """);
        source.replace("EntityType/spawn(ServerLevel, ItemStack, LivingEntity, BlockPos, EntitySpawnReason, boolean, boolean)/call spawn", """
                return this.spawn(level, postSpawnConfig, spawnPos, spawnReason, tryMoveDown, movedUp, createSpawnReason); // CraftBukkit
        """);
        source.replace("EntityType/appendCustomEntityStackConfig(PostSpawnProcessor<T>, Level, ItemStack, LivingEntity)/call andThen", """
                // CraftBukkit start - SPIGOT-5665
                return entityData != null ? initialConfig.andThen(entity -> {
                    try {
                        updateCustomEntityTag(level, user, entity, entityData);
                    } catch (Throwable t) {
                        LOGGER.warn("Error loading spawn egg NBT", t);
                    }
                }) : initialConfig;
                // CraftBukkit end
        """);
        source.replace("EntityType/spawn(ServerLevel, BlockPos, EntitySpawnReason)/call spawn", """
                // CraftBukkit start
                return this.spawn(level, spawnPos, spawnReason, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            public @Nullable T spawn(
                final ServerLevel level,
                final BlockPos spawnPos,
                final EntitySpawnReason spawnReason,
                final org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason creatureSpawnReason
            ) {
                return this.spawn(level, null, spawnPos, spawnReason, false, false, creatureSpawnReason);
                // CraftBukkit End
        """);
        source.insert("before EntityType/spawn(ServerLevel, PostSpawnProcessor<T>, BlockPos, EntitySpawnReason, boolean, boolean)/call create", """
                // CraftBukkit start
                return this.spawn(level, postSpawnConfig, spawnPos, spawnReason, tryMoveDown, movedUp, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            @Nullable
            public T spawn(
                final ServerLevel level,
                final @Nullable PostSpawnProcessor<T> postSpawnConfig,
                final BlockPos spawnPos,
                final EntitySpawnReason spawnReason,
                final boolean tryMoveDown,
                final boolean movedUp,
                final org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason creatureSpawnReason
            ) {
                // CraftBukkit end
                // Paper start - PreCreatureSpawnEvent
                com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                    org.bukkit.craftbukkit.util.CraftLocation.toBukkit(spawnPos, level),
                    org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(this),
                    creatureSpawnReason
                );
                if (!event.callEvent()) {
                    return null;
                }
                // Paper end - PreCreatureSpawnEvent
        """);
        source.replace("EntityType/spawn(ServerLevel, PostSpawnProcessor<T>, BlockPos, EntitySpawnReason, boolean, boolean)/call addFreshEntityWithPassengers", """
                    // CraftBukkit start
                    level.addFreshEntityWithPassengers(entity, creatureSpawnReason);
                    if (entity.isRemoved()) {
                        return null; // Don't return an entity when CreatureSpawnEvent is canceled
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityType/updateCustomEntityTag(Level, LivingEntity, Entity, TypedEntityData<EntityType<?>>)/call loadInto", """
                            // Paper start - filter out protected tags
                            if (user == null || !user.getBukkitEntity().hasPermission("minecraft.nbt.place")) {
                                for (net.minecraft.commands.arguments.NbtPathArgument.NbtPath tag : level.paperConfig().entities.spawning.filteredEntityTagNbtPaths) {
                                    tag.remove(entityData.getUnsafe());
                                }
                            }
                            // Paper end - filter out protected tags
        """);
        source.insert("before EntityType/create(ValueInput, Level, EntitySpawnRequest)/call ifElse", """
                // Paper start - Don't fire sync event during generation
                return create(input, level, request, false);
            }

            public static Optional<Entity> create(final ValueInput input, final Level level, final EntitySpawnRequest request, final boolean generation) {
                // Paper end - Don't fire sync event during generation
        """);
        source.replace("before EntityType/create(ValueInput, Level, EntitySpawnRequest)/call load", "after EntityType/create(ValueInput, Level, EntitySpawnRequest)/call warn", """
                    // Paper start - Don't fire sync event during generation
                    entity -> {
                        if (generation) entity.generation = true; // Paper - Don't fire sync event during generation
                        entity.load(input);
                    },
                    // Paper end - Don't fire sync event during generation
                    // Paper start - Add logging for debugging entity tags with invalid ids
                    () -> {
                        LOGGER.warn("Skipping Entity with id {}", input.getStringOr("id", "[invalid]"));
                        if ((DEBUG_ENTITIES_WITH_INVALID_IDS || level.getCraftServer().getServer().isDebugging()) && input instanceof TagValueInput tagInput) {
                            LOGGER.warn("Skipped entity tag: {}", tagInput.input);
                        }
                    }
                    // Paper end - Add logging for debugging entity tags with invalid ids
        """);
        source.insert("before EntityType/loadEntitiesRecursive(ValueInput.ValueInputList, Level, EntitySpawnReason)/call stream", """
                final java.util.Map<EntityType<?>, Integer> loadedEntityCounts = new java.util.HashMap<>(); // Paper - Entity load/save limit per chunk
        """);
        source.insert("before EntityType/loadEntitiesRecursive(ValueInput.ValueInputList, Level, EntitySpawnReason)/call accept", """
                    // Paper start - Entity load/save limit per chunk
                    final EntityType<?> entityType = entity.getType();
                    final int saveLimit = level.paperConfig().chunks.entityPerChunkSaveLimit.getOrDefault(entityType, -1);
                    if (saveLimit > -1) {
                        if (loadedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                            return null;
                        }
                        loadedEntityCounts.merge(entityType, 1, Integer::sum);
                    }
                    // Paper end - Entity load/save limit per chunk
        """);
        source.replace("EntityType/isAllowedInPeaceful()/modifiers", "    public final boolean isAllowedInPeaceful() {\n");
    }
}
