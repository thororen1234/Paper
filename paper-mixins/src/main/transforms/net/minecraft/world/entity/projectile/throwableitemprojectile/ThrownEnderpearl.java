package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.throwableitemprojectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownEnderpearl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ThrownEnderpearl/onHit(HitResult)/call nextFloat", """
                                // CraftBukkit start
                                // Store pre teleportation position as the teleport has been moved up.
                                final double preTeleportX = player.getX(), preTeleportY = player.getY(), preTeleportZ = player.getZ();
                                final float preTeleportYRot = player.getYRot(), preTeleportXRot = player.getXRot();
                                ServerPlayer newOwner = player.teleport(new TeleportTransition(
                                    level, teleportPos, Vec3.ZERO, 0.0F, 0.0F, Relative.ROTATION, TeleportTransition.DO_NOTHING).withCause(org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.ENDER_PEARL));
                                if (newOwner == null) {
                                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT);
                                    return;
                                }
                                // CraftBukkit end
        """);
        source.replace("before ThrownEnderpearl/onHit(HitResult)/call snapTo", "after ThrownEnderpearl/onHit(HitResult)/call addFreshEntity", """
                                        endermite.snapTo(preTeleportX, preTeleportY, preTeleportZ, preTeleportYRot, preTeleportXRot); // Paper - spawn endermite at pre teleport position as teleport has been moved up
                                        level.addFreshEntity(endermite, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.ENDER_PEARL); // Paper - add reason
        """);
        source.replace("ThrownEnderpearl/onHit(HitResult)/call teleport [1/2]", """
                                // CraftBukkit start - moved up
                                // ServerPlayer newOwner = player.teleport(
                                //    new TeleportTransition(level, teleportPos, Vec3.ZERO, 0.0F, 0.0F, Relative.ROTATION, TeleportTransition.DO_NOTHING)
                                // );
                                // CraftBukkit end - moved up
        """);
        source.replace("ThrownEnderpearl/onHit(HitResult)/call hurtServer", """
                                    newOwner.hurtServer(player.level(), this.damageSources().enderPearl().eventEntityDamager(this), 5.0F); // CraftBukkit // Paper - fix DamageSource API
        """);
        source.replace("ThrownEnderpearl/onHit(HitResult)/call discard [1/2]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ThrownEnderpearl/onHit(HitResult)/call discard [2/2]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ThrownEnderpearl/tick()/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ThrownEnderpearl/teleport(TeleportTransition)/call position", """
                    if (!this.level().paperConfig().misc.legacyEnderPearlBehavior) newEntity.placePortalTicket(BlockPos.containing(newEntity.position())); // Paper - Allow using old ender pearl behavior
        """);
        source.replace("ThrownEnderpearl/canTeleport(Level, Level)/call getOwner", """
                return from.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.END && to.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.OVERWORLD && this.getOwner() instanceof ServerPlayer player // CraftBukkit
        """);
    }
}
