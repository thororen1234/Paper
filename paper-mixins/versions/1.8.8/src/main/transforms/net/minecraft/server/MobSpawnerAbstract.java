package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobSpawnerAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.entity.SpawnerSpawnEvent;
        // CraftBukkit end
        """);
        source.insert("after MobSpawnerAbstract/spawnRange", """
            private int tickDelay = 0; // PaperSpigot
        """);
        source.insert("after MobSpawnerAbstract/getMobName()/equal_to", """
                    // CraftBukkit start - fix NPE
                    if (this.mobName == null) {
                        this.mobName = "Pig";
                    }
                    // CraftBukkit end
        """);
        source.replace("before MobSpawnerAbstract/g()/plus", "tail MobSpawnerAbstract/g()", """
                return this.a().isPlayerNearbyWhoAffectsSpawning((double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D, (double) this.requiredPlayerRange); // PaperSpigot - Affects Spawning API
        """);
        source.insert("head MobSpawnerAbstract/c()", """
                // PaperSpigot start - Configurable mob spawner tick rate
                if (spawnDelay > 0 && --tickDelay > 0) return;
                tickDelay = this.a().paperSpigotConfig.mobSpawnerTickRate;
                // PaperSpigot end
        """);
        source.replace("head MobSpawnerAbstract/c()/block [4/13]", "tail MobSpawnerAbstract/c()/block [4/13]", """
                            this.spawnDelay -= tickDelay; // PaperSpigot
        """);
        source.replace("before MobSpawnerAbstract/c()/if [4/10]", "head MobSpawnerAbstract/c()/block [6/13]", """
                        if (this.spawnDelay < -tickDelay) { // PaperSpigot
        """);
        source.replace("head MobSpawnerAbstract/c()/block [7/13]", "before MobSpawnerAbstract/c()/return [1/3]", """
                            this.spawnDelay -= tickDelay; // PaperSpigot
        """);
        source.replace("head MobSpawnerAbstract/a(Entity, boolean)/block [4/10]", "tail MobSpawnerAbstract/a(Entity, boolean)/block [4/10]", """
                        // CraftBukkit start - call SpawnerSpawnEvent, abort if cancelled
                        SpawnerSpawnEvent event = CraftEventFactory.callSpawnerSpawnEvent(entity, this.b().getX(), this.b().getY(), this.b().getZ());
                        if (!event.isCancelled()) {
                            entity.world.addEntity(entity, CreatureSpawnEvent.SpawnReason.SPAWNER); // CraftBukkit
                            // Spigot Start
                            if ( entity.world.spigotConfig.nerfSpawnerMobs )
                            {
                                entity.fromMobSpawner = true;
                            }
                            // Spigot End
                        }
                        // CraftBukkit end
        """);
        source.insert("after MobSpawnerAbstract/a(Entity, boolean)/call setPositionRotation", """
                            // CraftBukkit start - call SpawnerSpawnEvent, skip if cancelled
                            SpawnerSpawnEvent event = CraftEventFactory.callSpawnerSpawnEvent(entity2, this.b().getX(), this.b().getY(), this.b().getZ());
                            if (event.isCancelled()) {
                                continue;
                            }
        """);
        source.replace("head MobSpawnerAbstract/a(Entity, boolean)/block [8/10]", "tail MobSpawnerAbstract/a(Entity, boolean)/block [8/10]", """
                                entity.world.addEntity(entity2, CreatureSpawnEvent.SpawnReason.SPAWNER); // CraftBukkit
        """);
        source.replace("after MobSpawnerAbstract/a(Entity, boolean)/if [6/6]", "tail MobSpawnerAbstract/a(Entity, boolean)/block [9/10]", """
                    // Spigot start - call SpawnerSpawnEvent, abort if cancelled
                    SpawnerSpawnEvent event = CraftEventFactory.callSpawnerSpawnEvent(entity, this.b().getX(), this.b().getY(), this.b().getZ());
                    if (!event.isCancelled()) {
                        entity.world.addEntity(entity, CreatureSpawnEvent.SpawnReason.SPAWNER); // CraftBukkit
                        // Spigot Start
                        if ( entity.world.spigotConfig.nerfSpawnerMobs )
                        {
                            entity.fromMobSpawner = true;
                        }
                        // Spigot End
                    }
                    // Spigot end
        """);
    }
}
