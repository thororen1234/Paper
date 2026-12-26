package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BaseSpawner/spawnRange", "    private int tickDelay = 0; // Paper - Configurable mob spawner tick rate\n");
        source.insert("after BaseSpawner/setEntityId(EntityType<?>, Level, RandomSource, BlockPos)/call getKey", """
                this.spawnPotentials = WeightedList.of(); // CraftBukkit - SPIGOT-3496, MC-92282
        """);
        source.replace("BaseSpawner/isNearPlayer(Level, BlockPos)/call getX", """
                return level.hasNearbyAlivePlayerThatAffectsSpawning(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, this.requiredPlayerRange); // Paper - Affects Spawning API
        """);
        source.insert("before BaseSpawner/serverTick(ServerLevel, BlockPos)/call isNearPlayer", """
                if (spawnCount <= 0 || maxNearbyEntities <= 0) return; // Paper - Ignore impossible spawn tick
                // Paper start - Configurable mob spawner tick rate
                if (spawnDelay > 0 && --tickDelay > 0) return;
                tickDelay = level.paperConfig().tickRates.mobSpawner;
                if (tickDelay == -1) { return; } // If disabled
                // Paper end - Configurable mob spawner tick rate
        """);
        source.replace("BaseSpawner/serverTick(ServerLevel, BlockPos)/equal_to [1/4]", """
                    if (this.spawnDelay < -tickDelay) { // Paper - Configurable mob spawner tick rate
        """);
        source.replace("BaseSpawner/serverTick(ServerLevel, BlockPos)/postfix_decrement", """
                        this.spawnDelay -= tickDelay; // Paper - Configurable mob spawner tick rate
        """);
        source.insert("before BaseSpawner/serverTick(ServerLevel, BlockPos)/call loadEntityRecursive", """
                                    // Paper start - PreCreatureSpawnEvent
                                    com.destroystokyo.paper.event.entity.PreSpawnerSpawnEvent event = new com.destroystokyo.paper.event.entity.PreSpawnerSpawnEvent(
                                        org.bukkit.craftbukkit.util.CraftLocation.toBukkit(spawnPos, level),
                                        org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(entityType.get()),
                                        org.bukkit.craftbukkit.util.CraftLocation.toBukkit(pos, level)
                                    );
                                    if (!event.callEvent()) {
                                        delay = true;
                                        if (event.shouldAbortSpawn()) {
                                            break;
                                        }
                                        continue;
                                    }
                                    // Paper end - PreCreatureSpawnEvent

        """);
        if (source.version().equals("26.3")) {
            source.insert("after BaseSpawner/serverTick(ServerLevel, BlockPos)/call ifPresent", """
                                            // Spigot start
                                            if (mob.level().spigotConfig.nerfSpawnerMobs) {
                                                mob.aware = false;
                                            }
                                            // Spigot end
            """);
        } else {
            source.insert("after BaseSpawner/serverTick(ServerLevel, BlockPos)/call ifPresent", """
                                            // Spigot start
                                            if (mob.level().paperConfig().entities.spawning.spawnerMobs.nerf) {
                                                mob.aware = false;
                                            }
                                            // Spigot end
            """);
        }
        source.replace("BaseSpawner/serverTick(ServerLevel, BlockPos)/call tryAddFreshEntityWithPassengers", """
                                    // Paper start
                                    entity.spawnedViaMobSpawner = true;
                                    entity.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER;
                                    delay = true;
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callSpawnerSpawnEvent(entity, pos).isCancelled()) {
                                        continue;
                                    }
                                    if (!level.tryAddFreshEntityWithPassengers(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER)) {
                                        // Paper end
        """);
        source.replace("BaseSpawner/serverTick(ServerLevel, BlockPos)/assignment", """
                                    // delay = true; // Paper - moved up above cancellable event
        """);
        source.replace("BaseSpawner/load(Level, BlockPos, ValueInput)/call getShortOr", """
                this.spawnDelay = input.getIntOr("Paper.Delay", input.getShortOr("Delay", (short) 20)); // Paper - use int if set
        """);
        source.replace("before BaseSpawner/load(Level, BlockPos, ValueInput)/access minSpawnDelay", "after BaseSpawner/load(Level, BlockPos, ValueInput)/access maxSpawnDelay", """
                // Paper start - use int if set
                this.minSpawnDelay = input.getIntOr("Paper.MinSpawnDelay", input.getIntOr("MinSpawnDelay", 200));
                this.maxSpawnDelay = input.getIntOr("Paper.MaxSpawnDelay", input.getIntOr("MaxSpawnDelay", 800));
                // Paper end - use int if set
        """);
        source.replace("before BaseSpawner/save(ValueOutput)/access spawnDelay", "after BaseSpawner/save(ValueOutput)/access maxSpawnDelay", """
                // Paper start
                if (this.spawnDelay > Short.MAX_VALUE) {
                    output.putInt("Paper.Delay", this.spawnDelay);
                }
                output.putShort("Delay", (short) Math.min(Short.MAX_VALUE, this.spawnDelay));

                if (this.minSpawnDelay > Short.MAX_VALUE || this.maxSpawnDelay > Short.MAX_VALUE) {
                    output.putInt("Paper.MinSpawnDelay", this.minSpawnDelay);
                    output.putInt("Paper.MaxSpawnDelay", this.maxSpawnDelay);
                }
                output.putShort("MinSpawnDelay", (short) Math.min(Short.MAX_VALUE, this.minSpawnDelay));
                output.putShort("MaxSpawnDelay", (short) Math.min(Short.MAX_VALUE, this.maxSpawnDelay));
                // Paper end
        """);
    }
}
