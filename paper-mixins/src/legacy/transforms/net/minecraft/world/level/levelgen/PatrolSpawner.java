package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PatrolSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before PatrolSpawner/tick(ServerLevel, boolean, boolean)/use spawnMonsters",
            //?} else {
            /*"after PatrolSpawner/tick(ServerLevel, boolean, boolean)/world",
            *///?}
            """
                if (world.paperConfig().entities.behavior.pillagerPatrols.disable || world.paperConfig().entities.behavior.pillagerPatrols.spawnChance == 0) return 0; // Paper - Add option to disable pillager patrols & Pillager patrol spawn settings and per player options
        """);
        source.replace("before PatrolSpawner/tick(ServerLevel, boolean, boolean)/prefix_decrement", "after PatrolSpawner/tick(ServerLevel, boolean, boolean)/greater_than", """
                    // Paper start - Pillager patrol spawn settings and per player options
                    // Random player selection moved up for per player spawning and configuration
                    int j = world.players().size();
                    if (j < 1) {
                        return 0;
                    }

                    net.minecraft.server.level.ServerPlayer entityhuman = world.players().get(randomsource.nextInt(j));
                    if (entityhuman.isSpectator()) {
                        return 0;
                    }

                    int patrolSpawnDelay;
                    if (world.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.perPlayer) {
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
                        if (world.paperConfig().entities.behavior.pillagerPatrols.start.perPlayer) {
                            days = entityhuman.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.PLAY_TIME)) / 24000L; // PLAY_ONE_MINUTE is actually counting in ticks, a misnomer by Mojang
                        } else {
                            days = world.getDayTime() / 24000L;
                        }
                        if (world.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.perPlayer) {
                            entityhuman.patrolSpawnDelay += world.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.ticks + randomsource.nextInt(1200);
                        } else {
                            this.nextTick += world.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.ticks + randomsource.nextInt(1200);
                        }
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before PatrolSpawner/tick(ServerLevel, boolean, boolean)/use i", "after PatrolSpawner/tick(ServerLevel, boolean, boolean)/not_equal_to",
            //?} else {
            /*"before PatrolSpawner/tick(ServerLevel, boolean, boolean)/call isDay", "after PatrolSpawner/tick(ServerLevel, boolean, boolean)/not_equal_to",
            *///?}
            """
                        if (days >= world.paperConfig().entities.behavior.pillagerPatrols.start.day && world.isDay()) {
                            if (randomsource.nextDouble() >= world.paperConfig().entities.behavior.pillagerPatrols.spawnChance) {
                                // Paper end - Pillager patrol spawn settings and per player options
        """);
        source.replace("PatrolSpawner/tick(ServerLevel, boolean, boolean)/j", "");
        source.replace("PatrolSpawner/tick(ServerLevel, boolean, boolean)/call get", "");
    }
}
