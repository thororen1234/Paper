package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BaseSpawner/spawnRange", """
            private int tickDelay = 0; // Paper - Configurable mob spawner tick rate
        """);
        source.insert("tail BaseSpawner/setEntityId(EntityType<?>, Level, RandomSource, BlockPos)", """
                this.spawnPotentials = SimpleWeightedRandomList.empty(); // CraftBukkit - SPIGOT-3496, MC-92282
        """);
        source.replace("head BaseSpawner/isNearPlayer(Level, BlockPos)", "tail BaseSpawner/isNearPlayer(Level, BlockPos)", """
                return level.hasNearbyAlivePlayerThatAffectsSpawning(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, this.requiredPlayerRange); // Paper - Affects Spawning API
        """);
        source.insert("head BaseSpawner/serverTick(ServerLevel, BlockPos)", """
                if (spawnCount <= 0 || maxNearbyEntities <= 0) return; // Paper - Ignore impossible spawn tick
                // Paper start - Configurable mob spawner tick rate
                if (spawnDelay > 0 && --tickDelay > 0) return;
                tickDelay = serverLevel.paperConfig().tickRates.mobSpawner;
                if (tickDelay == -1) { return; } // If disabled
                // Paper end - Configurable mob spawner tick rate
        """);
        source.replace("after BaseSpawner/serverTick(ServerLevel, BlockPos)/call isNearPlayer", "after BaseSpawner/serverTick(ServerLevel, BlockPos)/equal_to [1/4]", """
                    if (this.spawnDelay < -tickDelay) { // Paper - Configurable mob spawner tick rate
        """);
        source.replace("BaseSpawner/serverTick(ServerLevel, BlockPos)/postfix_decrement", """
                        this.spawnDelay -= tickDelay; // Paper - Configurable mob spawner tick rate
        """);
        source.insert("before BaseSpawner/serverTick(ServerLevel, BlockPos)/entity", """
                                // Paper start - PreCreatureSpawnEvent
                                com.destroystokyo.paper.event.entity.PreSpawnerSpawnEvent event = new com.destroystokyo.paper.event.entity.PreSpawnerSpawnEvent(
                                    io.papermc.paper.util.MCUtil.toLocation(serverLevel, d, d1, d2),
                                    org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(optional.get()),
                                    io.papermc.paper.util.MCUtil.toLocation(serverLevel, pos)
                                );
                                if (!event.callEvent()) {
                                    flag = true;
                                    if (event.shouldAbortSpawn()) {
                                        break;
                                    }
                                    continue;
                                }
                                // Paper end - PreCreatureSpawnEvent

        """);
        source.insert("before BaseSpawner/serverTick(ServerLevel, BlockPos)/float_literal", """
                                entity.preserveMotion = true; // Paper - Fix Entity Teleportation and cancel velocity if teleported; preserve entity motion from tag
        """);
        source.insert("after BaseSpawner/serverTick(ServerLevel, BlockPos)/call ifPresent", """
                                    // Spigot start
                                    if (mob.level().spigotConfig.nerfSpawnerMobs) {
                                        mob.aware = false;
                                    }
                                    // Spigot end
        """);
        source.replace("BaseSpawner/serverTick(ServerLevel, BlockPos)/call tryAddFreshEntityWithPassengers", """
                                entity.spawnedViaMobSpawner = true; // Paper
                                entity.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER; // Paper - Entity#getEntitySpawnReason
                                flag = true; // Paper
                                // CraftBukkit start
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callSpawnerSpawnEvent(entity, pos).isCancelled()) {
                                    continue;
                                }
                                if (!serverLevel.tryAddFreshEntityWithPassengers(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER)) {
                                    // CraftBukkit end
        """);
        source.replace("BaseSpawner/serverTick(ServerLevel, BlockPos)/assignment", """
                                //flag = true; // Paper - moved up above cancellable event
        """);
        source.insert("head BaseSpawner/load(Level, BlockPos, CompoundTag)", """
                // Paper start - use larger int if set
                if (tag.contains("Paper.Delay")) {
                    this.spawnDelay = tag.getInt("Paper.Delay");
                } else {
        """);
        source.insert("before BaseSpawner/load(Level, BlockPos, CompoundTag)/flag", """
                }
                // Paper end
        """);
        source.insert("before BaseSpawner/load(Level, BlockPos, CompoundTag)/if [3/5]", """
                // Paper start - use ints if set
                if (tag.contains("Paper.MinSpawnDelay", net.minecraft.nbt.Tag.TAG_ANY_NUMERIC)) {
                    this.minSpawnDelay = tag.getInt("Paper.MinSpawnDelay");
                    this.maxSpawnDelay = tag.getInt("Paper.MaxSpawnDelay");
                    this.spawnCount = tag.getShort("SpawnCount");
                } else // Paper end
        """);
        source.replace("before BaseSpawner/load(Level, BlockPos, CompoundTag)/access minSpawnDelay", "after BaseSpawner/load(Level, BlockPos, CompoundTag)/access maxSpawnDelay", """
                    this.minSpawnDelay = tag.getInt("MinSpawnDelay"); // Paper - short -> int
                    this.maxSpawnDelay = tag.getInt("MaxSpawnDelay"); // Paper - short -> int
        """);
        source.replace("head BaseSpawner/save(CompoundTag)", "after BaseSpawner/save(CompoundTag)/access maxSpawnDelay", """
                // Paper start
                if (spawnDelay > Short.MAX_VALUE) {
                    tag.putInt("Paper.Delay", this.spawnDelay);
                }
                tag.putShort("Delay", (short) Math.min(Short.MAX_VALUE, this.spawnDelay));

                if (minSpawnDelay > Short.MAX_VALUE || maxSpawnDelay > Short.MAX_VALUE) {
                    tag.putInt("Paper.MinSpawnDelay", this.minSpawnDelay);
                    tag.putInt("Paper.MaxSpawnDelay", this.maxSpawnDelay);
                }

                tag.putShort("MinSpawnDelay", (short) Math.min(Short.MAX_VALUE, this.minSpawnDelay));
                tag.putShort("MaxSpawnDelay", (short) Math.min(Short.MAX_VALUE, this.maxSpawnDelay));
                // Paper end
        """);
    }
}
