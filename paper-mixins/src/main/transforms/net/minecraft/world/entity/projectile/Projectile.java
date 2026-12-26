package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Projectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Projectile/lastDeflectedBy", "    protected boolean hitCancelled = false; // CraftBukkit\n");
        source.insert("before Projectile/readAdditionalSaveData(ValueInput)/access leftOwner", """
                if (this instanceof net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl && this.level().paperConfig().fixes.disableUnloadedChunkEnderpearlExploit && this.level().paperConfig().misc.legacyEnderPearlBehavior) { this.owner = null; } // Paper - Reset pearls when they stop being ticked; Don't store shooter name for pearls to block enderpearl travel exploit
        """);
        if (source.version().equals("26.3")) {
            source.insert("before Projectile/shootFromRotation(Entity, float, float, float, float, float)/call add", """
                    // Paper start - allow disabling relative velocity
                    if (!sourceMovement.isFinite()) {
                        sourceMovement = Vec3.ZERO;
                    }
                    if (!source.level().paperConfig().misc.disableRelativeProjectileVelocity) {
            """);
            source.insert("after Projectile/shootFromRotation(Entity, float, float, float, float, float)/call add", """
                    }
                    // Paper end - allow disabling relative velocity
            """);
        } else {
            source.insert("before Projectile/shootFromRotation(Entity, float, float, float, float, float)/call onGround", """
                    // Paper start - allow disabling relative velocity
                    if (!sourceMovement.isFinite()) {
                        sourceMovement = Vec3.ZERO;
                    }
                    if (!source.level().paperConfig().misc.disableRelativeProjectileVelocity) {
            """);
            source.insert("after Projectile/shootFromRotation(Entity, float, float, float, float, float)/call onGround", """
                    }
                    // Paper end - allow disabling relative velocity
            """);
        }
        source.replace("Projectile/spawnProjectileFromRotation(Projectile.ProjectileFactory<T>, ServerLevel, ItemStack, LivingEntity, float, float, float)/use spawnProjectile", """
                // Paper start - PlayerLaunchProjectileEvent
                return spawnProjectileFromRotationDelayed(creator, serverLevel, itemStack, source, yOffset, pow, uncertainty).spawn();
            }
            public static <T extends Projectile> Delayed<T> spawnProjectileFromRotationDelayed(
                final Projectile.ProjectileFactory<T> creator,
                final ServerLevel serverLevel,
                final ItemStack itemStack,
                final LivingEntity source,
                final float yOffset,
                final float pow,
                final float uncertainty
            ) {
                return spawnProjectileDelayed(
                // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("Projectile/spawnProjectileUsingShoot(T, ServerLevel, ItemStack, double, double, double, float, float)/call shoot", """
                // Paper start - fixes and addition to spawn reason API
                return spawnProjectileUsingShootDelayed(projectile, serverLevel, itemStack, targetX, targetY, targetZ, pow, uncertainty).spawn();
            }

            public static <T extends Projectile> Delayed<T> spawnProjectileUsingShootDelayed(
                final T projectile,
                final ServerLevel serverLevel,
                final ItemStack itemStack,
                final double targetX,
                final double targetY,
                final double targetZ,
                final float pow,
                final float uncertainty
            ) {
                return spawnProjectileDelayed(projectile, serverLevel, itemStack, i -> projectile.shoot(targetX, targetY, targetZ, pow, uncertainty));
                // Paper end - fixes and addition to spawn reason API
        """);
        source.replace("before Projectile/spawnProjectile(T, ServerLevel, ItemStack, Consumer<T>)/call accept", "after Projectile/spawnProjectile(T, ServerLevel, ItemStack, Consumer<T>)/return", """
                // Paper start - delayed projectile spawning
                return spawnProjectileDelayed(projectile, serverLevel, itemStack, shootFunction).spawn();
            }

            public static <T extends Projectile> Delayed<T> spawnProjectileDelayed(T projectile, ServerLevel serverLevel, ItemStack itemStack, Consumer<T> adapter) {
                // Paper end - delayed projectile spawning
                adapter.accept(projectile);
                return new Delayed<>(projectile, serverLevel, itemStack); // Paper - delayed projectile spawning
        """);
        source.insert("before Projectile/applyOnProjectileSpawned(ServerLevel, ItemStack)", """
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
            }
            // Paper end - delayed projectile spawning

        """);
        source.insert("before Projectile/hitTargetOrDeflectSelf(HitResult)", """
            // CraftBukkit start - call projectile hit event
            public ProjectileDeflection preHitTargetOrDeflectSelf(HitResult hitResult) {
                org.bukkit.event.entity.ProjectileHitEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, hitResult);
                this.hitCancelled = event != null && event.isCancelled();
                if (hitResult.getType() == HitResult.Type.BLOCK || !this.hitCancelled) {
                    return this.hitTargetOrDeflectSelf(hitResult);
                }
                return ProjectileDeflection.NONE;
            }
            // CraftBukkit end

        """);
        source.insert("before Projectile/onHitBlock(BlockHitResult)/call getBlockPos", """
                // CraftBukkit start - cancellable hit event
                if (this.hitCancelled) {
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("before Projectile/onRedirectProjectile(Projectile)", """
            // Paper start
            public boolean canHitEntityPublic(final Entity target) {
                return this.canHitEntity(target);
            }
            // Paper end

        """);
        if (source.version().equals("26.3")) {
            source.insert("before Projectile/canHitEntity(Entity)/call isPassengerOfSameVehicle", """
                    // Paper start - Cancel hit for vanished entities
                    if (owner instanceof net.minecraft.server.level.ServerPlayer) {
                        org.bukkit.entity.Entity collided = entity.getBukkitEntity();
                        org.bukkit.entity.Player shooter = (org.bukkit.entity.Player) owner.getBukkitEntity();
                        if (!shooter.canSee(collided)) {
                            return false;
                        }
                    }
                    // Paper end - Cancel hit for vanished entities
            """);
        } else {
            source.insert("before Projectile/canHitEntity(Entity)/call isPartOfSameEntityGraph", """
                    // Paper start - Cancel hit for vanished entities
                    if (owner instanceof net.minecraft.server.level.ServerPlayer) {
                        org.bukkit.entity.Entity collided = entity.getBukkitEntity();
                        org.bukkit.entity.Player shooter = (org.bukkit.entity.Player) owner.getBukkitEntity();
                        if (!shooter.canSee(collided)) {
                            return false;
                        }
                    }
                    // Paper end - Cancel hit for vanished entities
            """);
        }
        source.replace("before Projectile/lerpRotation(float, float)/less_than", "after Projectile/lerpRotation(float, float)/while_loop [2/2]", """
                rotO += Math.round((rot - rotO) / 360.0F) * 360.0F; // Paper - stop large look changes from crashing the server
        """);
    }
}
