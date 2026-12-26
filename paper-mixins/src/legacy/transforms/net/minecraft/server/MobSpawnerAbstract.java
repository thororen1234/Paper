package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobSpawnerAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MobSpawnerAbstract/spawnRange", """
            private int tickDelay = 0; // Paper
        """);
        //? if < 1.11.2 {
        /*source.replace("before MobSpawnerAbstract/h()/plus", "tail MobSpawnerAbstract/h()", """
                return this.a().isPlayerNearby((double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D, (double) this.requiredPlayerRange, EntityHuman.affectsSpawningFilter()); // Paper - affectsSpawning filter
        """);
        *///?}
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
        source.replace("after MobSpawnerAbstract/c()/if [9/11]", "before MobSpawnerAbstract/c()/call triggerEffect", """
                        // Spigot Start
                        if ( entity.world.spigotConfig.nerfSpawnerMobs )
                        {
                            entity.fromMobSpawner = true;
                        }
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callSpawnerSpawnEvent(entity, blockposition).isCancelled()) {
                                    continue;
                                }
                        // Spigot End
                                ChunkRegionLoader.a(entity, world, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER); // CraftBukkit
        """);
    }
}
