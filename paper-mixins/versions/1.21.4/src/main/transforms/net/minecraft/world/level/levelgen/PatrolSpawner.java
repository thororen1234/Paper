package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PatrolSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PatrolSpawner/tick(ServerLevel, boolean, boolean)/use spawnEnemies", """
                if (level.paperConfig().entities.behavior.pillagerPatrols.disable || level.paperConfig().entities.behavior.pillagerPatrols.spawnChance == 0) return 0; // Paper - Add option to disable pillager patrols & Pillager patrol spawn settings and per player options
        """);
        source.replace("before PatrolSpawner/tick(ServerLevel, boolean, boolean)/postfix_decrement", "after PatrolSpawner/tick(ServerLevel, boolean, boolean)/greater_than", """
                    // this.nextTick--;
                    // if (this.nextTick > 0) {
                    //     return 0;
                    // } else {
                    //     this.nextTick = this.nextTick + 12000 + randomSource.nextInt(1200);
                    //     long l = level.getDayTime() / 24000L;
                    //     if (l < 5L || !level.isDay()) {
                    //         return 0;
                    //     } else if (randomSource.nextInt(5) != 0) {
                    // Paper start - Pillager patrol spawn settings and per player options
                    // Random player selection moved up for per player spawning and configuration
                    int size = level.players().size();
                    if (size < 1) {
        """);
        source.insert("tail PatrolSpawner/tick(ServerLevel, boolean, boolean)/block [5/22]", """
                    }

                    net.minecraft.server.level.ServerPlayer player = level.players().get(randomSource.nextInt(size));
                    if (player.isSpectator()) {
                        return 0;
                    }

                    int patrolSpawnDelay;
                    if (level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.perPlayer) {
                        --player.patrolSpawnDelay;
                        patrolSpawnDelay = player.patrolSpawnDelay;
        """);
        source.replace("before PatrolSpawner/tick(ServerLevel, boolean, boolean)/assignment", "after PatrolSpawner/tick(ServerLevel, boolean, boolean)/use l", """
                        this.nextTick--;
                        patrolSpawnDelay = this.nextTick;
                    }
                    if (patrolSpawnDelay > 0) {
                        return 0;
                    } else {
                        long days;
                        if (level.paperConfig().entities.behavior.pillagerPatrols.start.perPlayer) {
                            days = player.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.PLAY_TIME)) / 24000L; // PLAY_TIME is counting in ticks
                        } else {
                            days = level.getDayTime() / 24000L;
                        }
                        if (level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.perPlayer) {
                            player.patrolSpawnDelay += level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.ticks + randomSource.nextInt(1200);
                        } else {
                            this.nextTick += level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.ticks + randomSource.nextInt(1200);
                        }

                        if (days < level.paperConfig().entities.behavior.pillagerPatrols.start.day || !level.isDay()) {
        """);
        source.replace("PatrolSpawner/tick(ServerLevel, boolean, boolean)/not_equal_to", """
                        } else if (randomSource.nextDouble() >= level.paperConfig().entities.behavior.pillagerPatrols.spawnChance) {
                            // Paper end - Pillager patrol spawn settings and per player options
        """);
        source.replace("PatrolSpawner/tick(ServerLevel, boolean, boolean)/size", "");
        source.replace("PatrolSpawner/tick(ServerLevel, boolean, boolean)/player", "");
        source.replace("PatrolSpawner/spawnPatrolMember(ServerLevel, BlockPos, RandomSource, boolean)/call addFreshEntityWithPassengers", """
                        level.addFreshEntityWithPassengers(patrollingMonster, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.PATROL); // CraftBukkit
        """);
    }
}
