package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkShriekerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SculkShriekerBlockEntity/tryGetPlayer(Entity)/entity", """
                // Paper start - check global player list where appropriate; ensure level is the same for sculk events
                final ServerPlayer player = tryGetPlayer0(entity);
                return player != null && player.level() == entity.level() ? player : null;
            }
            @Nullable
            private static ServerPlayer tryGetPlayer0(@Nullable Entity entity) {
                // Paper end - check global player list where appropriate
        """);
        //? if >= 1.21.4 {
        source.replace("SculkShriekerBlockEntity/trySummonWarden(ServerLevel)/use level", """
                            EntityType.WARDEN, EntitySpawnReason.TRIGGERED, level, this.getBlockPos(), 20, 5, 6, SpawnUtil.Strategy.ON_TOP_OF_COLLIDER, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL, null // Paper - Entity#getEntitySpawnReason
        """);
        //?} else if >= 1.21.3 {
        /*source.replace("SculkShriekerBlockEntity/trySummonWarden(ServerLevel)/use world", """
                    && SpawnUtil.trySpawnMob(EntityType.WARDEN, EntitySpawnReason.TRIGGERED, world, this.getBlockPos(), 20, 5, 6, SpawnUtil.Strategy.ON_TOP_OF_COLLIDER, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL, null) // Paper - Entity#getEntitySpawnReason
        """);
        *///?} else {
        /*source.replace("before SculkShriekerBlockEntity/trySummonWarden(ServerLevel)/call isPresent", "after SculkShriekerBlockEntity/trySummonWarden(ServerLevel)/call trySpawnMob", """
                    && SpawnUtil.trySpawnMob(EntityType.WARDEN, MobSpawnType.TRIGGERED, world, this.getBlockPos(), 20, 5, 6, SpawnUtil.Strategy.ON_TOP_OF_COLLIDER, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL, null) // Paper - Entity#getEntitySpawnReason
        """);
        *///?}
    }
}
