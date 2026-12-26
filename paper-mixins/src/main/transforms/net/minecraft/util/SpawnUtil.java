package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnUtil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SpawnUtil/trySpawnMob(EntityType<T>, EntitySpawnReason, ServerLevel, BlockPos, int, int, int, SpawnUtil.Strategy, boolean)", "\n");
        source.insert("before SpawnUtil/trySpawnMob(EntityType<T>, EntitySpawnReason, ServerLevel, BlockPos, int, int, int, SpawnUtil.Strategy, boolean)/call mutable", """
                // CraftBukkit start
                return trySpawnMob(entityType, spawnReason, level, start, spawnAttempts, spawnRangeXZ, spawnRangeY, strategy, checkCollisions, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT, null); // Paper - pre creature spawn event
            }

            public static <T extends Mob> Optional<T> trySpawnMob(
                final EntityType<T> entityType,
                final EntitySpawnReason spawnReason,
                final ServerLevel level,
                final BlockPos start,
                final int spawnAttempts,
                final int spawnRangeXZ,
                final int spawnRangeY,
                final SpawnUtil.Strategy strategy,
                final boolean checkCollisions,
                final org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason,
                final @org.jspecify.annotations.Nullable Runnable onAbort // Paper - pre creature spawn event
            ) {
                // CraftBukkit end
        """);
        source.insert("before SpawnUtil/trySpawnMob(EntityType<T>, EntitySpawnReason, ServerLevel, BlockPos, int, int, int, SpawnUtil.Strategy, boolean)/call create", """
                        // Paper start - PreCreatureSpawnEvent
                        final com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                            org.bukkit.craftbukkit.util.CraftLocation.toBukkit(start, level),
                            org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(entityType),
                            reason
                        );
                        if (!event.callEvent()) {
                            if (event.shouldAbortSpawn()) {
                                if (onAbort != null) {
                                    onAbort.run();
                                }
                                return Optional.empty();
                            }
                            break;
                        }
                        // Paper end - PreCreatureSpawnEvent
        """);
        source.replace("SpawnUtil/trySpawnMob(EntityType<T>, EntitySpawnReason, ServerLevel, BlockPos, int, int, int, SpawnUtil.Strategy, boolean)/call addFreshEntityWithPassengers", """
                                level.addFreshEntityWithPassengers(mob, reason); // CraftBukkit
                                if (mob.isRemoved()) return Optional.empty(); // CraftBukkit
        """);
        source.replace("SpawnUtil/trySpawnMob(EntityType<T>, EntitySpawnReason, ServerLevel, BlockPos, int, int, int, SpawnUtil.Strategy, boolean)/call discard", """
                            mob.discard(null); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
