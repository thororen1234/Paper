package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnUtil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head SpawnUtil", "\n");
        source.insert("before SpawnUtil/trySpawnMob(EntityType<T>, EntitySpawnReason, ServerLevel, BlockPos, int, int, int, SpawnUtil.Strategy, boolean)/call mutable", """
                // CraftBukkit start
                return trySpawnMob(entityType, spawnReason, level, pos, attempts, range, yOffset, strategy, checkCollision, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT, null); // Paper - pre creature spawn event
            }

            public static <T extends Mob> Optional<T> trySpawnMob(
                EntityType<T> entityType,
                EntitySpawnReason spawnReason,
                ServerLevel level,
                BlockPos pos,
                int attempts,
                int range,
                int yOffset,
                SpawnUtil.Strategy strategy,
                boolean checkCollision,
                org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason,
                @javax.annotation.Nullable Runnable onAbort // Paper - pre creature spawn event
            ) {
                // CraftBukkit end
        """);
        source.insert("before SpawnUtil/trySpawnMob(EntityType<T>, EntitySpawnReason, ServerLevel, BlockPos, int, int, int, SpawnUtil.Strategy, boolean)/mob", """
                        // Paper start - PreCreatureSpawnEvent
                        final com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                            io.papermc.paper.util.MCUtil.toLocation(level, pos),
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
