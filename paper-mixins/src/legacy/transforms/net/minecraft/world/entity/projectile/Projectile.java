package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Projectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Projectile/getOwner()/type_cast", """
                    // Paper start - check all worlds
                    if (this.cachedOwner == null) {
                        for (final ServerLevel level : this.level.getServer().getAllLevels()) {
                            if (level == this.level) continue;
                            final Entity entity = level.getEntity(this.ownerUUID);
                            if (entity != null) {
                                this.cachedOwner = entity;
                                break;
                            }
                        }
                    }
                    // Paper end
        """);
        source.insert("after Projectile/readAdditionalSaveData(CompoundTag)/call getUUID", """
                    if (this instanceof ThrownEnderpearl && this.level != null && this.level.paperConfig.disableEnderpearlExploit) { this.ownerUUID = null; } // Paper - Don't store shooter name for pearls to block enderpearl travel exploit
        """);
        source.replace("before Projectile/shootFromRotation(Entity, float, float, float, float, float)/call add", "tail Projectile/shootFromRotation(Entity, float, float, float, float, float)",
        //? if >= 1.18.2 {
            """
                if (!shooter.level.paperConfig.disableRelativeProjectileVelocity) this.setDeltaMovement(this.getDeltaMovement().add(vec3d.x, shooter.isOnGround() ? 0.0D : vec3d.y, vec3d.z)); // Paper - allow disabling relative velocity
        """);
        //?} else {
        /*    """
                if (!user.level.paperConfig.disableRelativeProjectileVelocity) this.setDeltaMovement(this.getDeltaMovement().add(vec3d.x, user.isOnGround() ? 0.0D : vec3d.y, vec3d.z)); // Paper - allow disabling relative velocity
        """);
        *///?}
        source.insert("before Projectile/canHitEntity(Entity)/equal_to", """
                    // Paper start - Cancel hit for vanished players
                    if (entity1 instanceof net.minecraft.server.level.ServerPlayer && entity instanceof net.minecraft.server.level.ServerPlayer) {
                        org.bukkit.entity.Player collided = (org.bukkit.entity.Player) entity.getBukkitEntity();
                        org.bukkit.entity.Player shooter = (org.bukkit.entity.Player) entity1.getBukkitEntity();
                        if (!shooter.canSee(collided)) return false;
                    }
        """);
        source.insert("after Projectile/canHitEntity(Entity)/equal_to", """
                    // Paper end
        """);
    }
}
