package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PhantomSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PhantomSpawner/tick(ServerLevel, boolean, boolean)/randomsource", """
                    // Paper start - Ability to control player's insomnia and phantoms
                    if (world.paperConfig().entities.behavior.phantomsSpawnAttemptMaxSeconds <= 0) {
                        return 0;
                    }
                    // Paper end - Ability to control player's insomnia and phantoms
        """);
        source.replace("PhantomSpawner/tick(ServerLevel, boolean, boolean)/plus_assignment", """
                        // Paper start - Ability to control player's insomnia and phantoms
                        int spawnAttemptMinSeconds = world.paperConfig().entities.behavior.phantomsSpawnAttemptMinSeconds;
                        int spawnAttemptMaxSeconds = world.paperConfig().entities.behavior.phantomsSpawnAttemptMaxSeconds;
                        this.nextTick += (spawnAttemptMinSeconds + randomsource.nextInt(spawnAttemptMaxSeconds - spawnAttemptMinSeconds + 1)) * 20;
                        // Paper end - Ability to control player's insomnia and phantoms
        """);
        source.replace(
            //? if >= 1.21.3 {
            "PhantomSpawner/tick(ServerLevel, boolean, boolean)/call isSpectator",
            //?} else {
            /*"before PhantomSpawner/tick(ServerLevel, boolean, boolean)/call isSpectator", "before PhantomSpawner/tick(ServerLevel, boolean, boolean)/blockposition",
            *///?}
            """
                                if (!entityplayer.isSpectator() && (!world.paperConfig().entities.behavior.phantomsDoNotSpawnOnCreativePlayers || !entityplayer.isCreative())) { // Paper - Add phantom creative and insomniac controls
        """);
        source.replace(
            //? if >= 1.21.3 {
            "PhantomSpawner/tick(ServerLevel, boolean, boolean)/use j",
            //?} else {
            /*"before PhantomSpawner/tick(ServerLevel, boolean, boolean)/use j", "before PhantomSpawner/tick(ServerLevel, boolean, boolean)/call east",
            *///?}
            """
                                            if (randomsource.nextInt(j) >= world.paperConfig().entities.behavior.playerInsomniaStartTicks) { // Paper - Ability to control player's insomnia and phantoms
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before PhantomSpawner/tick(ServerLevel, boolean, boolean)/call create",
            //?} else {
            /*"after PhantomSpawner/tick(ServerLevel, boolean, boolean)/l",
            *///?}
            """
                                                        // Paper start - PhantomPreSpawnEvent
                                                        com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent event = new com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent(io.papermc.paper.util.MCUtil.toLocation(world, blockposition1), entityplayer.getBukkitEntity(), org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL);
                                                        if (!event.callEvent()) {
                                                            if (event.shouldAbortSpawn()) {
                                                                break;
                                                            }
                                                            continue;
                                                        }
                                                        // Paper end - PhantomPreSpawnEvent
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before PhantomSpawner/tick(ServerLevel, boolean, boolean)/call moveTo",
            //?} else {
            /*"after PhantomSpawner/tick(ServerLevel, boolean, boolean)/not_equal_to",
            *///?}
            """
                                                            entityphantom.setSpawningEntity(entityplayer.getUUID()); // Paper - PhantomPreSpawnEvent
        """);
    }
}
