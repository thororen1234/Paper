package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Projectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Projectile/lastDeflectedBy", """
            protected boolean hitCancelled = false; // CraftBukkit
        """);
        source.insert("tail Projectile/setOwner(Entity)", """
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
                if (this.cachedOwner != null && !this.cachedOwner.isRemoved() && this.projectileSource == null && this.cachedOwner.getBukkitEntity() instanceof org.bukkit.projectiles.ProjectileSource projSource) {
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
                    if (this instanceof ThrownEnderpearl && this.level().paperConfig().fixes.disableUnloadedChunkEnderpearlExploit && this.level().paperConfig().misc.legacyEnderPearlBehavior) { this.ownerUUID = null; } // Paper - Reset pearls when they stop being ticked; Don't store shooter name for pearls to block enderpearl travel exploit
        """);
        source.insert("before Projectile/shootFromRotation(Entity, float, float, float, float, float)/access x", """
                // Paper start - allow disabling relative velocity
                if (!shooter.level().paperConfig().misc.disableRelativeProjectileVelocity) {
        """);
        source.insert("tail Projectile/shootFromRotation(Entity, float, float, float, float, float)", """
                }
                // Paper end - allow disabling relative velocity
        """);
        source.replace("head Projectile/spawnProjectileFromRotation(Projectile.ProjectileFactory<T>, ServerLevel, ItemStack, LivingEntity, float, float, float)/block", "after Projectile/spawnProjectileFromRotation(Projectile.ProjectileFactory<T>, ServerLevel, ItemStack, LivingEntity, float, float, float)/use spawnProjectile", """
                // Paper start - PlayerLaunchProjectileEvent
                return spawnProjectileFromRotationDelayed(factory, level, spawnedFrom, owner, z, velocity, innaccuracy).spawn();
            }
            public static <T extends Projectile> Delayed<T> spawnProjectileFromRotationDelayed(Projectile.ProjectileFactory<T> factory, ServerLevel level, ItemStack spawnedFrom, LivingEntity owner, float z, float velocity, float innaccuracy) {
                return spawnProjectileDelayed(
                // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("head Projectile/spawnProjectileUsingShoot(T, ServerLevel, ItemStack, double, double, double, float, float)/block", "tail Projectile/spawnProjectileUsingShoot(T, ServerLevel, ItemStack, double, double, double, float, float)", """
            // Paper start - fixes and addition to spawn reason API
                return spawnProjectileUsingShootDelayed(projectile, level, spawnedFrom, x, y, z, velocity, inaccuracy).spawn();
            }
            public static <T extends Projectile> Delayed<T> spawnProjectileUsingShootDelayed(T projectile, ServerLevel level, ItemStack spawnedFrom, double x, double y, double z, float velocity, float inaccuracy) {
                return spawnProjectileDelayed(projectile, level, spawnedFrom, projectile1 -> projectile.shoot(x, y, z, velocity, inaccuracy));
            // Paper end - fixes and addition to spawn reason API
        """);
        source.insert("head Projectile/spawnProjectile(T, ServerLevel, ItemStack, Consumer<T>)", """
                // Paper start - delayed projectile spawning
                return spawnProjectileDelayed(projectile, level, stack, adapter).spawn();
            }
            public static <T extends Projectile> Delayed<T> spawnProjectileDelayed(T projectile, ServerLevel level, ItemStack stack, Consumer<T> adapter) {
                // Paper end - delayed projectile spawning
        """);
        source.replace("before Projectile/spawnProjectile(T, ServerLevel, ItemStack, Consumer<T>)/call addFreshEntity", "tail Projectile/spawnProjectile(T, ServerLevel, ItemStack, Consumer<T>)", """
                return new Delayed<>(projectile, level, stack); // Paper - delayed projectile spawning
            }

            // Paper start - delayed projectile spawning
            public record Delayed<T extends Projectile>(
                T projectile,
                ServerLevel world,
                ItemStack projectileStack
            ) {
                // Taken from net.minecraft.world.entity.projectile.Projectile.spawnProjectile(T, net.minecraft.server.level.ServerLevel, net.minecraft.world.item.ItemStack, java.util.function.Consumer<T>)
                public boolean attemptSpawn() {
                    if (!this.world.addFreshEntity(this.projectile)) return false;
                    this.projectile.applyOnProjectileSpawned(this.world, this.projectileStack);
                    return true;
                }

                public T spawn() {
                    this.attemptSpawn();
                    return this.projectile();
                }

                public boolean attemptSpawn(final org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                    if (!this.world.addFreshEntity(this.projectile, reason)) return false;
                    this.projectile.applyOnProjectileSpawned(this.world, this.projectileStack);
                    return true;
                }

                public T spawn(final org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                    this.attemptSpawn(reason);
                    return this.projectile();
                }
        """);
        source.insert("after Projectile/spawnProjectile(T, ServerLevel, ItemStack, Consumer<T>)", """
            // Paper end - delayed projectile spawning
        """);
        source.insert("before Projectile/hitTargetOrDeflectSelf(HitResult)", """
            // CraftBukkit start - call projectile hit event
            public ProjectileDeflection preHitTargetOrDeflectSelf(HitResult hitResult) { // Paper - protected -> public
                org.bukkit.event.entity.ProjectileHitEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, hitResult);
                this.hitCancelled = event != null && event.isCancelled();
                if (hitResult.getType() == HitResult.Type.BLOCK || !this.hitCancelled) {
                    return this.hitTargetOrDeflectSelf(hitResult);
                }
                return ProjectileDeflection.NONE;
            }
            // CraftBukkit end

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
        source.insert("head Projectile/onHitBlock(BlockHitResult)", """
                // CraftBukkit start - cancellable hit event
                if (this.hitCancelled) {
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("before Projectile/canHitEntity(Entity)", """
            // Paper start
            public boolean canHitEntityPublic(final Entity target) {
                return this.canHitEntity(target);
            }
            // Paper end

        """);
        source.insert("before Projectile/canHitEntity(Entity)/equal_to", """
                    // Paper start - Cancel hit for vanished players
                    if (owner instanceof net.minecraft.server.level.ServerPlayer && target instanceof net.minecraft.server.level.ServerPlayer) {
                        org.bukkit.entity.Player collided = (org.bukkit.entity.Player) target.getBukkitEntity();
                        org.bukkit.entity.Player shooter = (org.bukkit.entity.Player) owner.getBukkitEntity();
                        if (!shooter.canSee(collided)) {
                            return false;
                        }
                    }
                    // Paper end - Cancel hit for vanished players
        """);
        source.replace("head Projectile/lerpRotation(float, float)", "after Projectile/lerpRotation(float, float)/block [3/3]", """
                currentRotation += Math.round((targetRotation - currentRotation) / 360.0F) * 360.0F; // Paper - stop large look changes from crashing the server
        """);
    }
}
