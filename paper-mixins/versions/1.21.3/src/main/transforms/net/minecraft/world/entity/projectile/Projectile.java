package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Projectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Projectile/setOwner(Entity)/type_cast", "tail Projectile/setOwner(Entity)", """
                // Paper start - Refresh ProjectileSource for projectiles
                else {
                    this.ownerUUID = null;
                    this.cachedOwner = null;
                    this.projectileSource = null;
                }
                // Paper end - Refresh ProjectileSource for projectiles
                this.refreshProjectileSource(false); // Paper
            }
            // Paper start - Refresh ProjectileSource for projectiles
            public void refreshProjectileSource(boolean fillCache) {
                if (fillCache) {
                    this.getOwner();
                }
                if (this.cachedOwner != null && !this.cachedOwner.isRemoved() && this.projectileSource == null && this.cachedOwner.getBukkitEntity() instanceof ProjectileSource projSource) {
                    this.projectileSource = projSource;
                }
        """);
        source.insert("after Projectile/setOwner(Entity)", """
            // Paper end - Refresh ProjectileSource for projectiles
        """);
        source.insert("after Projectile/getOwner()/call isRemoved", """
                    this.refreshProjectileSource(false); // Paper - Refresh ProjectileSource for projectiles
        """);
        source.insert("after Projectile/getOwner()/assignment", """
                    this.refreshProjectileSource(false); // Paper - Refresh ProjectileSource for projectiles
        """);
        source.insert("after Projectile/readAdditionalSaveData(CompoundTag)/call getUUID", """
                    if (this instanceof ThrownEnderpearl && this.level() != null && this.level().paperConfig().fixes.disableUnloadedChunkEnderpearlExploit && this.level().paperConfig().misc.legacyEnderPearlBehavior) { this.ownerUUID = null; } // Paper - Reset pearls when they stop being ticked; Don't store shooter name for pearls to block enderpearl travel exploit
        """);
        source.replace("after Projectile/shootFromRotation(Entity, float, float, float, float, float)/vec3d", "before Projectile/shootFromRotation(Entity, float, float, float, float, float)/access x", """
                // Paper start - allow disabling relative velocity
                if (!shooter.level().paperConfig().misc.disableRelativeProjectileVelocity) {
        """);
        source.insert("tail Projectile/shootFromRotation(Entity, float, float, float, float, float)", """
                }
                // Paper end - allow disabling relative velocity
        """);
        source.replace("head Projectile/spawnProjectileFromRotation(Projectile.ProjectileFactory<T>, ServerLevel, ItemStack, LivingEntity, float, float, float)", "after Projectile/spawnProjectileFromRotation(Projectile.ProjectileFactory<T>, ServerLevel, ItemStack, LivingEntity, float, float, float)/use world", """
            // Paper start - PlayerLaunchProjectileEvent
                return spawnProjectileFromRotationDelayed(creator, world, projectileStack, shooter, roll, power, divergence).spawn();
            }
            public static <T extends Projectile> Delayed<T> spawnProjectileFromRotationDelayed(Projectile.ProjectileFactory<T> creator, ServerLevel world, ItemStack projectileStack, LivingEntity shooter, float roll, float power, float divergence) {
                return Projectile.spawnProjectileDelayed(creator.create(world, shooter, projectileStack), world, projectileStack, (iprojectile) -> {
            // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("head Projectile/spawnProjectileUsingShoot(T, ServerLevel, ItemStack, double, double, double, float, float)", "after Projectile/spawnProjectileUsingShoot(T, ServerLevel, ItemStack, double, double, double, float, float)/use world", """
            // Paper start - fixes and addition to spawn reason API
                return spawnProjectileUsingShootDelayed(projectile, world, projectileStack, velocityX, velocityY, velocityZ, power, divergence).spawn();
            }
            public static <T extends Projectile> Delayed<T> spawnProjectileUsingShootDelayed(T projectile, ServerLevel world, ItemStack projectileStack, double velocityX, double velocityY, double velocityZ, float power, float divergence) {
                return Projectile.spawnProjectileDelayed(projectile, world, projectileStack, (iprojectile) -> {
            // Paper end - fixes and addition to spawn reason API
        """);
        source.insert("before Projectile/spawnProjectile(T, ServerLevel, ItemStack, Consumer<T>)", """
            // Paper start - delayed projectile spawning
            public record Delayed<T extends Projectile>(
                T projectile,
                ServerLevel world,
                ItemStack projectileStack
            ) {
                // Taken from net.minecraft.world.entity.projectile.Projectile.spawnProjectile(T, net.minecraft.server.level.ServerLevel, net.minecraft.world.item.ItemStack, java.util.function.Consumer<T>)
                public boolean attemptSpawn() {
                    if (!world.addFreshEntity(projectile)) return false;
                    projectile.applyOnProjectileSpawned(this.world, this.projectileStack);
                    return true;
                }

                public T spawn() {
                    this.attemptSpawn();
                    return projectile();
                }

                public boolean attemptSpawn(final org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                    if (!world.addFreshEntity(projectile, reason)) return false;
                    projectile.applyOnProjectileSpawned(this.world, this.projectileStack);
                    return true;
                }

                public T spawn(final org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                    this.attemptSpawn(reason);
                    return projectile();
                }
            }
            // Paper end - delayed projectile spawning

        """);
        source.insert("head Projectile/spawnProjectile(T, ServerLevel, ItemStack, Consumer<T>)", """
            // Paper start - delayed projectile spawning
                return spawnProjectileDelayed(projectile, world, projectileStack, beforeSpawn).spawn();
            }
            public static <T extends Projectile> Delayed<T> spawnProjectileDelayed(T projectile, ServerLevel world, ItemStack projectileStack, Consumer<T> beforeSpawn) {
            // Paper end - delayed projectile spawning
        """);
        source.replace("before Projectile/spawnProjectile(T, ServerLevel, ItemStack, Consumer<T>)/if", "tail Projectile/spawnProjectile(T, ServerLevel, ItemStack, Consumer<T>)", """
                return new Delayed<>(projectile, world, projectileStack); // Paper - delayed projectile spawning
        """);
        source.replace("before Projectile/preHitTargetOrDeflectSelf(HitResult)", "after Projectile/preHitTargetOrDeflectSelf(HitResult)/modifiers", """
            public ProjectileDeflection preHitTargetOrDeflectSelf(HitResult movingobjectposition) { // Paper - protected -> public
        """);
        source.replace("Projectile/deflect(ProjectileDeflection, Entity, Entity, boolean)/use owner", """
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
