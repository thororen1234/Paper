package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.hurtingprojectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LargeFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LargeFireball/<init>(EntityType<? extends LargeFireball>, Level)/call super", """
                this.isIncendiary = (level instanceof ServerLevel serverLevel) && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING); // CraftBukkit
        """);
        source.insert("after LargeFireball/<init>(Level, LivingEntity, Vec3, int)/use this", """
                this.isIncendiary = (level instanceof ServerLevel serverLevel) && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING); // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.replace("before LargeFireball/onHit(HitResult)/call get", "after LargeFireball/onHit(HitResult)/call discard", """
                        // boolean grief = serverLevel.getGameRules().get(GameRules.MOB_GRIEFING); // CraftBukkit - baked into fields (see constructor)
                        // CraftBukkit start - fire ExplosionPrimeEvent
                        org.bukkit.event.entity.ExplosionPrimeEvent event = new org.bukkit.event.entity.ExplosionPrimeEvent((org.bukkit.entity.Explosive) this.getBukkitEntity());
                        if (event.callEvent()) {
                            this.level().explode(this, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB);
                        }
                        // CraftBukkit end - fire ExplosionPrimeEvent
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
            """);
        } else {
            source.replace("LargeFireball/onHit(HitResult)/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
            """);
            source.replace("before LargeFireball/explode(ServerLevel)/call get", "after LargeFireball/explode(ServerLevel)/call getX", """
                    // boolean grief = serverLevel.getGameRules().get(GameRules.MOB_GRIEFING); // CraftBukkit - baked into fields (see constructor)
                    // CraftBukkit start - fire ExplosionPrimeEvent
                    org.bukkit.event.entity.ExplosionPrimeEvent event = new org.bukkit.event.entity.ExplosionPrimeEvent((org.bukkit.entity.Explosive) this.getBukkitEntity());
                    if (event.callEvent()) {
                        this.level().explode(this, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB);
                    }
                    // CraftBukkit end - fire ExplosionPrimeEvent
            """);
        }
        source.replace("LargeFireball/readAdditionalSaveData(ValueInput)/call getByteOr", """
                this.bukkitYield = this.explosionPower = input.getByteOr("ExplosionPower", (byte)1); // CraftBukkit - set bukkitYield when setting explosionPower
        """);
    }
}
