package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobSpawnerPatrol implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access nbt", """
        import net.minecraft.server.level.EntityPlayer;
        """);
        source.insert("after access server", """
        import net.minecraft.stats.StatisticList;
        """);
        source.replace("MobSpawnerPatrol/a", """
            private int a;private int getSpawnDelay() { return a; } private void setSpawnDelay(int spawnDelay) { this.a = spawnDelay; } // Paper - OBFHELPER
        """);
        source.insert("after MobSpawnerPatrol/a(WorldServer, boolean, boolean)/flag", """
                if (worldserver.paperConfig.disablePillagerPatrols || worldserver.paperConfig.patrolSpawnChance == 0) return 0; // Paper
        """);
        source.replace("before MobSpawnerPatrol/a(WorldServer, boolean, boolean)/prefix_decrement", "after MobSpawnerPatrol/a(WorldServer, boolean, boolean)/greater_than", """
                    // Paper start - Patrol settings
                    // Random player selection moved up for per player spawning and configuration
                    int j = worldserver.getPlayers().size();
                    if (j < 1) {
                        return 0;
                    }

                    EntityPlayer entityhuman = worldserver.getPlayers().get(random.nextInt(j));
                    if (entityhuman.isSpectator()) {
                        return 0;
                    }

                    int patrolSpawnDelay;
                    if (worldserver.paperConfig.patrolPerPlayerDelay) {
                        --entityhuman.patrolSpawnDelay;
                        patrolSpawnDelay = entityhuman.patrolSpawnDelay;
                    } else {
                        setSpawnDelay(getSpawnDelay() - 1);
                        patrolSpawnDelay = getSpawnDelay();
                    }

                    if (patrolSpawnDelay > 0) {
        """);
        source.replace("before MobSpawnerPatrol/a(WorldServer, boolean, boolean)/plus_assignment", "after MobSpawnerPatrol/a(WorldServer, boolean, boolean)/i", """
                        long days;
                        if (worldserver.paperConfig.patrolPerPlayerStart) {
                            days = entityhuman.getStatisticManager().getStatisticValue(StatisticList.CUSTOM.get(StatisticList.PLAY_ONE_MINUTE)) / 24000L; // PLAY_ONE_MINUTE is actually counting in ticks, a misnomer by Mojang
                        } else {
                            days = worldserver.getDayTime() / 24000L;
                        }
                        if (worldserver.paperConfig.patrolPerPlayerDelay) {
                            entityhuman.patrolSpawnDelay += worldserver.paperConfig.patrolDelay + random.nextInt(1200);
                        } else {
                            setSpawnDelay(getSpawnDelay() + worldserver.paperConfig.patrolDelay + random.nextInt(1200));
                        }
        """);
        source.replace("before MobSpawnerPatrol/a(WorldServer, boolean, boolean)/call isDay", "after MobSpawnerPatrol/a(WorldServer, boolean, boolean)/not_equal_to", """
                        if (days >= worldserver.paperConfig.patrolStartDay && worldserver.isDay()) {
                            if (random.nextDouble() >= worldserver.paperConfig.patrolSpawnChance) {
                                // Paper end
        """);
        source.replace("MobSpawnerPatrol/a(WorldServer, boolean, boolean)/j", "");
        source.replace("MobSpawnerPatrol/a(WorldServer, boolean, boolean)/call get", "");
        source.replace("after MobSpawnerPatrol/a(WorldServer, BlockPosition, Random, boolean)/call prepare", "after MobSpawnerPatrol/a(WorldServer, BlockPosition, Random, boolean)/call addAllEntities", """
                        worldserver.addAllEntities(entitymonsterpatrolling, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.PATROL); // CraftBukkit
        """);
    }
}
