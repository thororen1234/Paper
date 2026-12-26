package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Projectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Projectile/setOwner(Entity)/if", "tail Projectile/setOwner(Entity)", """
                // Paper start - Refresh ProjectileSource for projectiles
                else {
                    this.ownerUUID = null;
                    this.cachedOwner = null;
                    this.projectileSource = null;
                }
                // Paper end - Refresh ProjectileSource for projectiles
                this.refreshProjectileSource(false); // Paper
        """);
        source.insert("after Projectile/setOwner(Entity)", """
            // Paper start - Refresh ProjectileSource for projectiles
            public void refreshProjectileSource(boolean fillCache) {
                if (fillCache) {
                    this.getOwner();
                }
                if (this.cachedOwner != null && !this.cachedOwner.isRemoved() && this.projectileSource == null && this.cachedOwner.getBukkitEntity() instanceof ProjectileSource projSource) {
                    this.projectileSource = projSource;
                }
            }
            // Paper end - Refresh ProjectileSource for projectiles
        """);
        source.insert("after Projectile/getOwner()/call isRemoved", """
                    this.refreshProjectileSource(false); // Paper - Refresh ProjectileSource for projectiles
        """);
        source.insert("after Projectile/getOwner()/assignment", """
                            this.refreshProjectileSource(false); // Paper - Refresh ProjectileSource for projectiles
        """);
        source.insert("after Projectile/readAdditionalSaveData(CompoundTag)/null_literal", """
                    if (this instanceof ThrownEnderpearl && this.level() != null && this.level().paperConfig().fixes.disableUnloadedChunkEnderpearlExploit) { this.ownerUUID = null; } // Paper - Reset pearls when they stop being ticked; Don't store shooter name for pearls to block enderpearl travel exploit
        """);
        source.replace("after Projectile/shootFromRotation(Entity, float, float, float, float, float)/vec3d", "before Projectile/shootFromRotation(Entity, float, float, float, float, float)/call add", """
                // Paper start - allow disabling relative velocity
                if (!shooter.level().paperConfig().misc.disableRelativeProjectileVelocity) {
        """);
        source.insert("tail Projectile/shootFromRotation(Entity, float, float, float, float, float)", """
                }
                // Paper end - allow disabling relative velocity
        """);
        source.replace("before Projectile/preHitTargetOrDeflectSelf(HitResult)", "head Projectile/preHitTargetOrDeflectSelf(HitResult)", """
            public ProjectileDeflection preHitTargetOrDeflectSelf(HitResult movingobjectposition) { // Paper - protected -> public
        """);
        source.replace("after Projectile/deflect(ProjectileDeflection, Entity, Entity, boolean)/call deflect", "after Projectile/deflect(ProjectileDeflection, Entity, Entity, boolean)/call setOwner", """
                    // Paper start - Fix PickupStatus getting reset
                    if (this instanceof AbstractArrow arrow) {
                        arrow.setOwner(owner, false);
                    } else {
                        this.setOwner(owner);
                    }
                    // Paper end - Fix PickupStatus getting reset
        """);
        source.insert("before Projectile/canHitEntity(Entity)/equal_to", """
                    // Paper start - Cancel hit for vanished players
                    if (entity1 instanceof net.minecraft.server.level.ServerPlayer && entity instanceof net.minecraft.server.level.ServerPlayer) {
                        org.bukkit.entity.Player collided = (org.bukkit.entity.Player) entity.getBukkitEntity();
                        org.bukkit.entity.Player shooter = (org.bukkit.entity.Player) entity1.getBukkitEntity();
                        if (!shooter.canSee(collided)) {
                            return false;
                        }
                    }
                    // Paper end - Cancel hit for vanished players
        """);
        source.replace("head Projectile/lerpRotation(float, float)", "after Projectile/lerpRotation(float, float)/block [3/3]", """
                prevRot += Math.round((newRot - prevRot) / 360.0F) * 360.0F; // Paper - stop large look changes from crashing the server
        """);
    }
}
