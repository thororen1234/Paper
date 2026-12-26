package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnUtil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SpawnUtil/trySpawnMob(EntityType<T>, EntitySpawnReason, ServerLevel, BlockPos, int, int, int, SpawnUtil.Strategy)/return", "tail SpawnUtil/trySpawnMob(EntityType<T>, EntitySpawnReason, ServerLevel, BlockPos, int, int, int, SpawnUtil.Strategy)", """
                return SpawnUtil.trySpawnMob(entityType, reason, world, pos, tries, horizontalRange, verticalRange, requirements, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT, null); // Paper
        """);
        source.replace("before SpawnUtil/trySpawnMob(EntityType<T>, EntitySpawnReason, ServerLevel, BlockPos, int, int, int, SpawnUtil.Strategy, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)", "after SpawnUtil/trySpawnMob(EntityType<T>, EntitySpawnReason, ServerLevel, BlockPos, int, int, int, SpawnUtil.Strategy, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/i", """
            public static <T extends Mob> Optional<T> trySpawnMob(EntityType<T> entitytypes, EntitySpawnReason entityspawnreason, ServerLevel worldserver, BlockPos blockposition, int i, int j, int k, SpawnUtil.Strategy spawnutil_a, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason, @javax.annotation.Nullable Runnable onAbort) {  // Paper - pre creature spawn event
        """);
        source.insert("before SpawnUtil/trySpawnMob(EntityType<T>, EntitySpawnReason, ServerLevel, BlockPos, int, int, int, SpawnUtil.Strategy, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/t0", """
                        // Paper start - PreCreatureSpawnEvent
                        com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                            io.papermc.paper.util.MCUtil.toLocation(worldserver, blockposition),
                            org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(entitytypes),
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
    }
}
