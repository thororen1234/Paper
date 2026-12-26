package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EntityType/<init>(EntityType.EntityFactory<T>, MobCategory, boolean, boolean, boolean, boolean, ImmutableSet<Block>, EntityDimensions, float, int, int, FeatureFlagSet)", """
               // Paper start
                this(factory, spawnGroup, saveable, summonable, fireImmune, spawnableFarFromPlayer, canSpawnInside, dimensions, spawnBoxScale, maxTrackDistance, trackTickInterval, requiredFeatures, "custom");
            }
            public EntityType(EntityType.EntityFactory<T> factory, MobCategory spawnGroup, boolean saveable, boolean summonable, boolean fireImmune, boolean spawnableFarFromPlayer, ImmutableSet<Block> canSpawnInside, EntityDimensions dimensions, float spawnBoxScale, int maxTrackDistance, int trackTickInterval, FeatureFlagSet requiredFeatures, String id) {
                this.tickTimer = co.aikar.timings.MinecraftTimings.getEntityTimings(id, "tick");
                this.inactiveTickTimer = co.aikar.timings.MinecraftTimings.getEntityTimings(id, "inactiveTick");
                this.passengerTickTimer = co.aikar.timings.MinecraftTimings.getEntityTimings(id, "passengerTick");
                this.passengerInactiveTickTimer = co.aikar.timings.MinecraftTimings.getEntityTimings(id, "passengerInactiveTick");
                // Paper end
        """);
        source.replace("before EntityType/spawn(ServerLevel, ItemStack, Player, BlockPos, MobSpawnType, boolean, boolean)/return", "tail EntityType/spawn(ServerLevel, ItemStack, Player, BlockPos, MobSpawnType, boolean, boolean)", """
                return this.spawn(world, stack, player, pos, spawnReason, alignPosition, invertY, spawnReason == MobSpawnType.DISPENSER ? org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DISPENSE_EGG : org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG); // Paper - use correct spawn reason for dispenser spawn eggs
        """);
        source.insert("before EntityType/spawn(ServerLevel, Consumer<T>, BlockPos, MobSpawnType, boolean, boolean, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/t0", """
                // Paper start - PreCreatureSpawnEvent
                com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                    io.papermc.paper.util.MCUtil.toLocation(worldserver, blockposition),
                    org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(this),
                    spawnReason
                );
                if (!event.callEvent()) {
                    return null;
                }
                // Paper end - PreCreatureSpawnEvent
        """);
        source.insert("after EntityType/updateCustomEntityTag(Level, Player, Entity, CustomData)/call isOp", """
                            // Paper start - filter out protected tags
                            if (player == null || !player.getBukkitEntity().hasPermission("minecraft.nbt.place")) {
                                nbt = nbt.update((compound) -> {
                                    for (net.minecraft.commands.arguments.NbtPathArgument.NbtPath tag : world.paperConfig().entities.spawning.filteredEntityTagNbtPaths) {
                                        tag.remove(compound);
                                    }
                                });
                            }
                            // Paper end - filter out protected tags

        """);
        source.insert("head EntityType/create(CompoundTag, Level)", """
                // Paper start - Don't fire sync event during generation
                return create(nbt, world, false);
            }
            public static Optional<Entity> create(CompoundTag nbt, Level world, boolean generation) {
                // Paper end - Don't fire sync event during generation
        """);
        source.insert("after EntityType/create(CompoundTag, Level)/entity", """
                    if (generation) entity.generation = true; // Paper - Don't fire sync event during generation
        """);
        source.replace("head EntityType/by(CompoundTag)", "tail EntityType/by(CompoundTag)", """
                return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.tryParse(nbt.getString("id"))); // Paper - Validate ResourceLocation
        """);
        source.insert("head EntityType/loadEntitiesRecursive(List<? extends Tag>, Level)/anonymous", """
                    final java.util.Map<EntityType<?>, Integer> loadedEntityCounts = new java.util.HashMap<>(); // Paper - Entity load/save limit per chunk
        """);
        source.insert("after EntityType/loadEntitiesRecursive(List<? extends Tag>, Level)/anonymous/tryAdvance(Consumer<? super Entity>)/entity", """
                                // Paper start - Entity load/save limit per chunk
                                final EntityType<?> entityType = entity.getType();
                                final int saveLimit = world.paperConfig().chunks.entityPerChunkSaveLimit.getOrDefault(entityType, -1);
                                if (saveLimit > -1) {
                                    if (this.loadedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                                        return null;
                                    }
                                    this.loadedEntityCounts.merge(entityType, 1, Integer::sum);
                                }
                                // Paper end - Entity load/save limit per chunk
        """);
        source.insert("before EntityType/trackDeltas()", """
            // Paper start - timings
            public final co.aikar.timings.Timing tickTimer;
            public final co.aikar.timings.Timing inactiveTickTimer;
            public final co.aikar.timings.Timing passengerTickTimer;
            public final co.aikar.timings.Timing passengerInactiveTickTimer;
            // Paper end
        """);
        source.replace("before EntityType/Builder/build(String)/return", "tail EntityType/Builder/build(String)", """
                    return new EntityType<>(this.factory, this.category, this.serialize, this.summon, this.fireImmune, this.canSpawnFarFromPlayer, this.immuneTo, this.dimensions.withAttachments(this.attachments), this.spawnDimensionsScale, this.clientTrackingRange, this.updateInterval, this.requiredFeatures, id); // Paper - add id
        """);
    }
}
