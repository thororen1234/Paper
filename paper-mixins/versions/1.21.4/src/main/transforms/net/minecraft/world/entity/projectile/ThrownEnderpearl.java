package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownEnderpearl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ThrownEnderpearl/onHit(HitResult)/use GameRules", """
                                // CraftBukkit start
                                ServerPlayer serverPlayer1 = serverPlayer.teleport(new TeleportTransition(serverLevel, vec3, Vec3.ZERO, 0.0F, 0.0F, Relative.union(Relative.ROTATION, Relative.DELTA), TeleportTransition.DO_NOTHING, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.ENDER_PEARL));
                                if (serverPlayer1 == null) {
                                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT);
                                    return;
                                }
                                // CraftBukkit end
        """);
        source.replace("ThrownEnderpearl/onHit(HitResult)/call addFreshEntity", """
                                        serverLevel.addFreshEntity(endermite, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.ENDER_PEARL);
        """);
        source.replace("ThrownEnderpearl/onHit(HitResult)/serverPlayer1", """
                                // CraftBukkit start - moved up
                                // ServerPlayer serverPlayer1 = serverPlayer.teleport(
                                //     new TeleportTransition(
                                //         serverLevel, vec3, Vec3.ZERO, 0.0F, 0.0F, Relative.union(Relative.ROTATION, Relative.DELTA), TeleportTransition.DO_NOTHING
                                //     )
                                // );
                                // CraftBukkit end - moved up
        """);
        source.replace("ThrownEnderpearl/onHit(HitResult)/call enderPearl", """
                                    serverPlayer1.hurtServer(serverPlayer.serverLevel(), this.damageSources().enderPearl().customEventDamager(this), 5.0F); // CraftBukkit // Paper - fix DamageSource API
        """);
        source.replace("before ThrownEnderpearl/onHit(HitResult)/use this [15/16]", "tail ThrownEnderpearl/onHit(HitResult)/block [4/14]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("head ThrownEnderpearl/onHit(HitResult)/block [14/14]", "tail ThrownEnderpearl/onHit(HitResult)/block [14/14]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ThrownEnderpearl/tick()/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ThrownEnderpearl/teleport(TeleportTransition)/use BlockPos", """
                    if (!this.level().paperConfig().misc.legacyEnderPearlBehavior) entity.placePortalTicket(BlockPos.containing(entity.position())); // Paper - Allow using old ender pearl behavior
        """);
        source.replace("head ThrownEnderpearl/canTeleport(Level, Level)/block", "after ThrownEnderpearl/canTeleport(Level, Level)/equal_to", """
                return fromLevel.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.END && toLevel.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.OVERWORLD && this.getOwner() instanceof ServerPlayer serverPlayer // CraftBukkit
        """);
    }
}
