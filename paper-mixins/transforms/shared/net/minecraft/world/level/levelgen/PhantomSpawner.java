package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PhantomSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PhantomSpawner/tick(ServerLevel, boolean)/call getRandom", """
                        // Paper start - Ability to control player's insomnia and phantoms
                        if (level.paperConfig().entities.behavior.phantomsSpawnAttemptMaxSeconds <= 0 || level.paperConfig().entities.behavior.playerInsomniaStartTicks < 0) {
                            return;
                        }
                        // Paper end - Ability to control player's insomnia and phantoms
        """);
        source.replace("PhantomSpawner/tick(ServerLevel, boolean)/call nextInt [1/6]", """
                            // Paper start - Ability to control player's insomnia and phantoms
                            int spawnAttemptMinSeconds = level.paperConfig().entities.behavior.phantomsSpawnAttemptMinSeconds;
                            int spawnAttemptMaxSeconds = level.paperConfig().entities.behavior.phantomsSpawnAttemptMaxSeconds;
                            this.nextTick += (spawnAttemptMinSeconds + random.nextInt(spawnAttemptMaxSeconds - spawnAttemptMinSeconds + 1)) * 20;
                            // Paper end - Ability to control player's insomnia and phantoms
        """);
        source.replace("PhantomSpawner/tick(ServerLevel, boolean)/call isSpectator", """
                                    if (!player.isSpectator() && (!level.paperConfig().entities.behavior.phantomsDoNotSpawnOnCreativePlayers || !player.isCreative())) { // Paper - Add phantom creative and insomniac controls
        """);
        source.replace("PhantomSpawner/tick(ServerLevel, boolean)/use value", """
                                                if (random.nextInt(value) >= level.paperConfig().entities.behavior.playerInsomniaStartTicks) { // Paper - Ability to control player's insomnia and phantoms
        """);
        source.insert("before PhantomSpawner/tick(ServerLevel, boolean)/call create", """
                                                            // Paper start - PhantomPreSpawnEvent
                                                            com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent event = new com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent(org.bukkit.craftbukkit.util.CraftLocation.toBukkit(spawnPos, level), player.getBukkitEntity(), org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL);
                                                            if (!event.callEvent()) {
                                                                if (event.shouldAbortSpawn()) {
                                                                    break;
                                                                }
                                                                continue;
                                                            }
                                                            // Paper end - PhantomPreSpawnEvent
        """);
        source.insert("before PhantomSpawner/tick(ServerLevel, boolean)/call snapTo", """
                                                                phantom.spawningEntity = player.getUUID(); // Paper - PhantomPreSpawnEvent
        """);
        source.replace("PhantomSpawner/tick(ServerLevel, boolean)/call addFreshEntityWithPassengers", """
                                                                level.addFreshEntityWithPassengers(phantom, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL); // CraftBukkit
        """);
    }
}
