package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PhantomSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access nbt", """
        import io.papermc.paper.util.MCUtil;
        """);
        source.insert("before PhantomSpawner/tick(ServerLevel, boolean, boolean)/randomsource", """
                    // Paper start
                    if (world.paperConfig().entities.behavior.phantomsSpawnAttemptMaxSeconds <= 0) {
                        return 0;
                    }
                    // Paper end
        """);
        source.replace("PhantomSpawner/tick(ServerLevel, boolean, boolean)/plus_assignment", """
                        // Paper start
                        int spawnAttemptMinSeconds = world.paperConfig().entities.behavior.phantomsSpawnAttemptMinSeconds;
                        int spawnAttemptMaxSeconds = world.paperConfig().entities.behavior.phantomsSpawnAttemptMaxSeconds;
                        this.nextTick += (spawnAttemptMinSeconds + randomsource.nextInt(spawnAttemptMaxSeconds - spawnAttemptMinSeconds + 1)) * 20;
                        // Paper end
        """);
        source.replace("before PhantomSpawner/tick(ServerLevel, boolean, boolean)/call isSpectator", "before PhantomSpawner/tick(ServerLevel, boolean, boolean)/blockposition", """
                                if (!entityhuman.isSpectator() && (!world.paperConfig().entities.behavior.phantomsDoNotSpawnOnCreativePlayers || !entityhuman.isCreative())) { // Paper
        """);
        source.replace("before PhantomSpawner/tick(ServerLevel, boolean, boolean)/use j", "before PhantomSpawner/tick(ServerLevel, boolean, boolean)/call east", """
                                            if (randomsource.nextInt(j) >= world.paperConfig().entities.behavior.playerInsomniaStartTicks) { // Paper
        """);
        source.insert("after PhantomSpawner/tick(ServerLevel, boolean, boolean)/l", """
                                                        // Paper start
                                                        com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent event = new com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent(MCUtil.toLocation(world, blockposition1), ((ServerPlayer) entityhuman).getBukkitEntity(), org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL);
                                                        if (!event.callEvent()) {
                                                            if (event.shouldAbortSpawn()) {
                                                                break;
                                                            }
                                                            continue;
                                                        }
                                                        // Paper end
        """);
        source.insert("after PhantomSpawner/tick(ServerLevel, boolean, boolean)/not_equal_to", """
                                                            entityphantom.setSpawningEntity(entityhuman.getUUID()); // Paper
        """);
    }
}
