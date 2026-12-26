package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PhantomSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PhantomSpawner/tick(ServerLevel, boolean, boolean)/randomSource", """
                    // Paper start - Ability to control player's insomnia and phantoms
                    if (level.paperConfig().entities.behavior.phantomsSpawnAttemptMaxSeconds <= 0) {
                        return 0;
                    }
                    // Paper end - Ability to control player's insomnia and phantoms
        """);
        source.replace("before PhantomSpawner/tick(ServerLevel, boolean, boolean)/plus [1/5]", "before PhantomSpawner/tick(ServerLevel, boolean, boolean)/call getSkyDarken", """
                        // Paper start - Ability to control player's insomnia and phantoms
                        int spawnAttemptMinSeconds = level.paperConfig().entities.behavior.phantomsSpawnAttemptMinSeconds;
                        int spawnAttemptMaxSeconds = level.paperConfig().entities.behavior.phantomsSpawnAttemptMaxSeconds;
                        this.nextTick += (spawnAttemptMinSeconds + randomSource.nextInt(spawnAttemptMaxSeconds - spawnAttemptMinSeconds + 1)) * 20;
                        // Paper end - Ability to control player's insomnia and phantoms
        """);
        source.replace("PhantomSpawner/tick(ServerLevel, boolean, boolean)/call isSpectator", """
                                if (!serverPlayer.isSpectator() && (!level.paperConfig().entities.behavior.phantomsDoNotSpawnOnCreativePlayers || !serverPlayer.isCreative())) { // Paper - Add phantom creative and insomniac controls
        """);
        source.replace("PhantomSpawner/tick(ServerLevel, boolean, boolean)/use i1", """
                                            if (randomSource.nextInt(i1) >= level.paperConfig().entities.behavior.playerInsomniaStartTicks) { // Paper - Ability to control player's insomnia and phantoms
        """);
        source.insert("before PhantomSpawner/tick(ServerLevel, boolean, boolean)/phantom", """
                                                        // Paper start - PhantomPreSpawnEvent
                                                        com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent event = new com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent(io.papermc.paper.util.MCUtil.toLocation(level, blockPos1), serverPlayer.getBukkitEntity(), org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL);
                                                        if (!event.callEvent()) {
                                                            if (event.shouldAbortSpawn()) {
                                                                break;
                                                            }
                                                            continue;
                                                        }
                                                        // Paper end - PhantomPreSpawnEvent
        """);
        source.insert("before PhantomSpawner/tick(ServerLevel, boolean, boolean)/call moveTo", """
                                                            phantom.spawningEntity = serverPlayer.getUUID(); // Paper - PhantomPreSpawnEvent
        """);
        source.replace("PhantomSpawner/tick(ServerLevel, boolean, boolean)/call addFreshEntityWithPassengers", """
                                                            level.addFreshEntityWithPassengers(phantom, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL); // CraftBukkit
        """);
    }
}
