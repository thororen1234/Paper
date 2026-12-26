package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LargeFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail LargeFireball/<init>(EntityType<? extends LargeFireball>, Level)", """
                this.isIncendiary = (level instanceof ServerLevel serverLevel) && serverLevel.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING); // CraftBukkit
        """);
        source.insert("tail LargeFireball/<init>(Level, LivingEntity, Vec3, int)", """
                this.isIncendiary = (level instanceof ServerLevel serverLevel) && serverLevel.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING); // CraftBukkit
        """);
        source.replace("before LargeFireball/onHit(HitResult)/call getX", "after LargeFireball/onHit(HitResult)/call discard", """
                    // CraftBukkit start - fire ExplosionPrimeEvent
                    org.bukkit.event.entity.ExplosionPrimeEvent event = new org.bukkit.event.entity.ExplosionPrimeEvent((org.bukkit.entity.Explosive) this.getBukkitEntity());
                    this.level().getCraftServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        // give 'this' instead of (Entity) null so we know what causes the damage
                        this.level().explode(this, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB);
                    }
                    // CraftBukkit end
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("LargeFireball/readAdditionalSaveData(CompoundTag)/use this", """
                    // CraftBukkit - set bukkitYield when setting explosionpower
                    this.bukkitYield = this.explosionPower = compound.getByte("ExplosionPower");
        """);
    }
}
