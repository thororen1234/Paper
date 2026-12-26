package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PatrolSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access server", """
        import net.minecraft.server.level.ServerPlayer;
        import net.minecraft.stats.Stats;
        """);
        source.replace("after access monster", "after access Player", "");
        source.insert("after PatrolSpawner/tick(ServerLevel, boolean, boolean)/world", """
                if (world.paperConfig.disablePillagerPatrols || world.paperConfig.patrolSpawnChance == 0) return 0; // Paper
        """);
        source.replace("before PatrolSpawner/tick(ServerLevel, boolean, boolean)/prefix_decrement", "after PatrolSpawner/tick(ServerLevel, boolean, boolean)/greater_than", """
                    // Paper start - Patrol settings
                    // Random player selection moved up for per player spawning and configuration
                    int j = world.players().size();
                    if (j < 1) {
                        return 0;
                    }

                    ServerPlayer entityhuman = world.players().get(random.nextInt(j));
                    if (entityhuman.isSpectator()) {
                        return 0;
                    }

                    int patrolSpawnDelay;
                    if (world.paperConfig.patrolPerPlayerDelay) {
                        --entityhuman.patrolSpawnDelay;
                        patrolSpawnDelay = entityhuman.patrolSpawnDelay;
                    } else {
                        this.nextTick--;
                        patrolSpawnDelay = this.nextTick;
                    }

                    if (patrolSpawnDelay > 0) {
        """);
        source.replace("before PatrolSpawner/tick(ServerLevel, boolean, boolean)/plus_assignment", "after PatrolSpawner/tick(ServerLevel, boolean, boolean)/i", """
                        long days;
                        if (world.paperConfig.patrolPerPlayerStart) {
                            days = entityhuman.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) / 24000L; // PLAY_ONE_MINUTE is actually counting in ticks, a misnomer by Mojang
                        } else {
                            days = world.getDayTime() / 24000L;
                        }
                        if (world.paperConfig.patrolPerPlayerDelay) {
                            entityhuman.patrolSpawnDelay += world.paperConfig.patrolDelay + random.nextInt(1200);
                        } else {
                            this.nextTick += world.paperConfig.patrolDelay + random.nextInt(1200);
                        }
        """);
        source.replace("before PatrolSpawner/tick(ServerLevel, boolean, boolean)/call isDay", "after PatrolSpawner/tick(ServerLevel, boolean, boolean)/not_equal_to", """
                        if (days >= world.paperConfig.patrolStartDay && world.isDay()) {
                            if (random.nextDouble() >= world.paperConfig.patrolSpawnChance) {
                                // Paper end
        """);
        source.replace("PatrolSpawner/tick(ServerLevel, boolean, boolean)/j", "");
        source.replace("PatrolSpawner/tick(ServerLevel, boolean, boolean)/call get", "");
    }
}
