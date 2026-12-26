package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkShriekerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SculkShriekerBlockEntity/tryGetPlayer(Entity)/annotation", """
            // Paper start - check global player list where appropriate; ensure level is the same for sculk events
                final ServerPlayer player = tryGetPlayer0(sourceEntity);
                return player != null && sourceEntity != null && player.level() == sourceEntity.level() ? player : null;
            }
            @Nullable
            private static ServerPlayer tryGetPlayer0(final @Nullable Entity sourceEntity) {
            // Paper end - check global player list where appropriate
        """);
        if (source.version().equals("26.3")) {
            source.insert("before SculkShriekerBlockEntity/tryGetPlayer(Entity)/block [5/5]", """
                    // Paper start - Backport MC-311924 fix
                    } else if (sourceEntity instanceof ItemEntity item && item.getOwner() instanceof ServerPlayer player) {
                        return player;
                    } else if (sourceEntity instanceof net.minecraft.world.entity.decoration.BlockAttachedEntity entity
                        && entity.getLastDamageSource() != null
                        && entity.getLastDamageSource().getEntity() instanceof ServerPlayer player) {
                        return player;
            """);
            source.replace("SculkShriekerBlockEntity/tryGetPlayer(Entity)/item", """
                        return sourceEntity instanceof net.minecraft.world.entity.decoration.ArmorStand armorStand
                            && armorStand.getLastDamageSource() != null
                            && armorStand.getLastDamageSource().getEntity() instanceof ServerPlayer player
                            ? player
                            : null;
            """);
            source.insert("after SculkShriekerBlockEntity/tryGetPlayer(Entity)/if", "        // Paper end - Backport MC-311924 fix\n");
        }
        source.replace("SculkShriekerBlockEntity/trySummonWarden(ServerLevel)/call getBlockPos", """
                            EntityTypes.WARDEN, EntitySpawnReason.TRIGGERED, level, this.getBlockPos(), 20, 5, 6, SpawnUtil.Strategy.ON_TOP_OF_COLLIDER, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL, null // Paper - Entity#getEntitySpawnReason
        """);
    }
}
