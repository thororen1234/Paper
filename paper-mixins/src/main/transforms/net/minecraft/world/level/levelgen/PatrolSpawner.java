package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PatrolSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PatrolSpawner/tick(ServerLevel, boolean)/use spawnEnemies", """
                if (level.paperConfig().entities.behavior.pillagerPatrols.disable || level.paperConfig().entities.behavior.pillagerPatrols.spawnChance == 0) return; // Paper - Add option to disable pillager patrols & Pillager patrol spawn settings and per player options
        """);
        source.replace("before PatrolSpawner/tick(ServerLevel, boolean)/postfix_decrement", "after PatrolSpawner/tick(ServerLevel, boolean)/call size", """
                        // this.nextTick--;
                        // Paper start - Pillager patrol spawn settings and per player options
                        int playerCount = level.players().size();
                        if (playerCount < 1) {
                            return;
                        }

                        net.minecraft.server.level.ServerPlayer player = level.players().get(random.nextInt(playerCount));
                        if (player.isSpectator()) {
                            return;
                        }

                        int patrolSpawnDelay;
                        if (level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.perPlayer) {
                            --player.patrolSpawnDelay;
                            patrolSpawnDelay = player.patrolSpawnDelay;
                        } else {
                            this.nextTick--;
                            patrolSpawnDelay = this.nextTick;
                        }
                        if (patrolSpawnDelay <= 0) {
                            long dayCount;
                            if (level.paperConfig().entities.behavior.pillagerPatrols.start.perPlayer) {
                                dayCount = player.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.PLAY_TIME)) / net.minecraft.SharedConstants.TICKS_PER_GAME_DAY; // PLAY_TIME is counting in ticks
                            } else {
                                dayCount = level
                                    .registryAccess()
                                    .get(net.minecraft.world.timeline.Timelines.OVERWORLD_DAY)
                                    .map(timeline -> timeline.value().getPeriodCount(level.clockManager()))
                                    .orElse(0);
                            }
                            if (level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.perPlayer) {
                                player.patrolSpawnDelay += level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.ticks + random.nextInt(1200);
                            } else {
                                this.nextTick += level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.ticks + random.nextInt(1200);
                            }

                            if (dayCount >= level.paperConfig().entities.behavior.pillagerPatrols.start.day && level.isBrightOutside()) {
                                if (random.nextDouble() < level.paperConfig().entities.behavior.pillagerPatrols.spawnChance) {
                                    // Paper end - Pillager patrol spawn settings and per player options
        """);
        source.replace("PatrolSpawner/tick(ServerLevel, boolean)/player", "");
        source.replace("PatrolSpawner/spawnPatrolMember(ServerLevel, BlockPos, RandomSource, boolean)/call addFreshEntityWithPassengers", """
                    level.addFreshEntityWithPassengers(mob, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.PATROL); // CraftBukkit
        """);
    }
}
