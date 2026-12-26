package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access UUID", """
        import java.util.Set; // Paper
        """);
        source.insert("before EntityType/<init>(EntityType.EntityFactory<T>, MobCategory, boolean, boolean, boolean, boolean, ImmutableSet<Block>, EntityDimensions, int, int)", """
            // Paper start - add id
            public final String id;

        """);
        source.insert("head EntityType/<init>(EntityType.EntityFactory<T>, MobCategory, boolean, boolean, boolean, boolean, ImmutableSet<Block>, EntityDimensions, int, int)", """
                this(factory, spawnGroup, saveable, summonable, fireImmune, spawnableFarFromPlayer, canSpawnInside, dimensions, maxTrackDistance, trackTickInterval, "custom");
            }
            public EntityType(EntityType.EntityFactory<T> factory, MobCategory spawnGroup, boolean saveable, boolean summonable, boolean fireImmune, boolean spawnableFarFromPlayer, ImmutableSet<Block> canSpawnInside, EntityDimensions dimensions, int maxTrackDistance, int trackTickInterval, String id) {
                // Paper end
        """);
        source.insert("tail EntityType/<init>(EntityType.EntityFactory<T>, MobCategory, boolean, boolean, boolean, boolean, ImmutableSet<Block>, EntityDimensions, int, int)", """

                // Paper start - timings
                this.id = id;
                this.tickTimer = co.aikar.timings.MinecraftTimings.getEntityTimings(id, "tick");
                this.inactiveTickTimer = co.aikar.timings.MinecraftTimings.getEntityTimings(id, "inactiveTick");
                this.passengerTickTimer = co.aikar.timings.MinecraftTimings.getEntityTimings(id, "passengerTick");
                this.passengerInactiveTickTimer = co.aikar.timings.MinecraftTimings.getEntityTimings(id, "passengerInactiveTick");
                // Paper end
        """);
        source.insert("before EntityType/spawnCreature(ServerLevel, CompoundTag, Component, Player, BlockPos, MobSpawnType, boolean, boolean, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/t0", """
                // Paper start - add consumer to modify entity before spawn
                return this.spawnCreature(worldserver, nbttagcompound, ichatbasecomponent, entityhuman, blockposition, enummobspawn, flag, flag1, spawnReason, null);
            }
            @Nullable
            public T spawnCreature(ServerLevel worldserver, @Nullable CompoundTag nbttagcompound, @Nullable Component ichatbasecomponent, @Nullable Player entityhuman, BlockPos blockposition, MobSpawnType enummobspawn, boolean flag, boolean flag1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason, @Nullable java.util.function.Consumer<T> op) {
                // Paper end
                // Paper start - Call PreCreatureSpawnEvent
                org.bukkit.entity.EntityType type = org.bukkit.entity.EntityType.fromName(EntityType.getKey(this).getPath());
                if (type != null) {
                    com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event;
                    event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                        net.minecraft.server.MCUtil.toLocation(worldserver, blockposition),
                        type,
                        spawnReason
                    );
                    if (!event.callEvent()) {
                        return null;
                    }
                }
                // Paper end
        """);
        source.insert("after EntityType/spawnCreature(ServerLevel, CompoundTag, Component, Player, BlockPos, MobSpawnType, boolean, boolean, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/t0", """
                if (t0 != null && op != null) op.accept(t0); // Paper
        """);
        source.insert("head EntityType/loadEntitiesRecursive(List<? extends net.minecraft.nbt.Tag>, Level)/anonymous", """
                    final java.util.Map<EntityType<?>, Integer> loadedEntityCounts = new java.util.HashMap<>(); // Paper
        """);
        source.insert("after EntityType/loadEntitiesRecursive(List<? extends net.minecraft.nbt.Tag>, Level)/anonymous/tryAdvance(Consumer<? super Entity>)/entity", """
                                // Paper start
                                final EntityType<?> entityType = entity.getType();
                                final int saveLimit = world.paperConfig.entityPerChunkSaveLimits.getOrDefault(entityType, -1);
                                if (saveLimit > -1) {
                                    if (this.loadedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                                        return null;
                                    }
                                    this.loadedEntityCounts.merge(entityType, 1, Integer::sum);
                                }
                                // Paper end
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
                    return new EntityType<>(this.factory, this.category, this.serialize, this.summon, this.fireImmune, this.canSpawnFarFromPlayer, this.immuneTo, this.dimensions, this.clientTrackingRange, this.updateInterval, id); // Paper - add id
        """);
        source.insert("tail EntityType", """

            // Paper start
            public static Set<ResourceLocation> getEntityNameList() {
                return Registry.ENTITY_TYPE.keySet();
            }
            // Paper end
        """);
    }
}
