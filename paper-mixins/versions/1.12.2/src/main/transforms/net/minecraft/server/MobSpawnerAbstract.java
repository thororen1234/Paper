package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobSpawnerAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use com", """

        """);
        source.replace("after MobSpawnerAbstract/e", "before MobSpawnerAbstract/i", """
            public int minSpawnDelay = 200; // CraftBukkit private -> public
            public int maxSpawnDelay = 800; // CraftBukkit private -> public
            public int spawnCount = 4; // CraftBukkit private -> public
        """);
        source.replace("after MobSpawnerAbstract/i", "after MobSpawnerAbstract/spawnRange", """
            public int maxNearbyEntities = 6; // CraftBukkit private -> public
            public int requiredPlayerRange = 16; // CraftBukkit private -> public
            public int spawnRange = 4; // CraftBukkit private -> public
            private int tickDelay = 0; // Paper
        """);
        source.insert("after MobSpawnerAbstract/setMobName(MinecraftKey)/call b", """
                    this.mobs.clear(); // CraftBukkit - SPIGOT-3496, MC-92282
        """);
        source.insert("head MobSpawnerAbstract/c()", """
                // Paper start - Configurable mob spawner tick rate
                if (spawnDelay > 0 && --tickDelay > 0) return;
                tickDelay = this.a().paperConfig.mobSpawnerTickRate;
                // Paper end
        """);
        source.replace("head MobSpawnerAbstract/c()/block [5/15]", "tail MobSpawnerAbstract/c()/block [5/15]", """
                            this.spawnDelay -= tickDelay; // Paper
        """);
        source.replace("before MobSpawnerAbstract/c()/if [4/11]", "head MobSpawnerAbstract/c()/block [7/15]", """
                        if (this.spawnDelay < -tickDelay) { // Paper
        """);
        source.replace("head MobSpawnerAbstract/c()/block [8/15]", "before MobSpawnerAbstract/c()/return [1/3]", """
                            this.spawnDelay -= tickDelay; // Paper
        """);
        source.insert("after MobSpawnerAbstract/c()/d5", """
                            // Paper start
                            if (this.getMobName() == null) {
                                return;
                            }
                            String key = this.getMobName().getKey();
                            org.bukkit.entity.EntityType type = org.bukkit.entity.EntityType.fromName(key);
                            if (type != null) {
                                com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event;
                                event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                                        MCUtil.toLocation(world, d3, d4, d5),
                                        type,
                                        org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER
                                );
                                if (!event.callEvent()) {
                                    flag = true;
                                    if (event.shouldAbortSpawn()) {
                                        break;
                                    }
                                    continue;
                                }
                            }
                            // Paper end
        """);
        source.insert("after MobSpawnerAbstract/c()/if [9/11]", """
                                entity.spawnedViaMobSpawner = true; // Paper
                                // Spigot Start
                                if ( entity.world.spigotConfig.nerfSpawnerMobs )
                                {
                                    entity.fromMobSpawner = true;
                                }
        """);
        source.replace("before MobSpawnerAbstract/c()/call a [10/10]", "before MobSpawnerAbstract/c()/call triggerEffect", """
                                flag = true; // Paper

                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callSpawnerSpawnEvent(entity, blockposition).isCancelled()) {
                                    continue;
                                }
                                // Spigot End
                                ChunkRegionLoader.a(entity, world, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER); // CraftBukkit
        """);
        source.replace("before MobSpawnerAbstract/c()/assignment [4/4]", "tail MobSpawnerAbstract/c()/block [12/15]", """
                                /*flag = true;*/ // Paper - moved up above cancellable event
        """);
    }
}
