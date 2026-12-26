package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityWitherSkull implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.entity.ExplosionPrimeEvent; // CraftBukkit
        """);
        source.insert("before EntityWitherSkull/a(MovingObjectPosition)/if [3/9]", """
                        // Spigot start
                        boolean didDamage = false;
        """);
        source.replace("before EntityWitherSkull/a(MovingObjectPosition)/call mobAttack", "before EntityWitherSkull/a(MovingObjectPosition)/call isAlive",
        //? if >= 1.10.2 {
            """
                            didDamage = movingobjectposition.entity.damageEntity(DamageSource.projectile(this, shooter), 8.0F);
                            if (didDamage) { // CraftBukkit
        """);
        //?} else {
        /*    """
                            didDamage = movingobjectposition.entity.damageEntity(DamageSource.projectile(this, shooter), 8.0F);
                            if (didDamage) {
        """);
        *///?}
        source.replace("EntityWitherSkull/a(MovingObjectPosition)/call heal", """
                                    this.shooter.heal(5.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.WITHER); // CraftBukkit
        """);
        source.replace("EntityWitherSkull/a(MovingObjectPosition)/access MAGIC", """
                            didDamage = movingobjectposition.entity.damageEntity(DamageSource.MAGIC, 5.0F);
        """);
        source.replace("before EntityWitherSkull/a(MovingObjectPosition)/instance_of", "before EntityWitherSkull/a(MovingObjectPosition)/b0", """
                        if (didDamage && movingobjectposition.entity instanceof EntityLiving) {
                        // Spigot end
        """);
        //? if >= 1.13.2 {
        source.replace("EntityWitherSkull/a(MovingObjectPosition)/multiply", """
                                ((EntityLiving) movingobjectposition.entity).addEffect(new MobEffect(MobEffects.WITHER, 20 * b0, 1), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        //?}
        source.replace("before EntityWitherSkull/a(MovingObjectPosition)/string_literal", "before EntityWitherSkull/a(MovingObjectPosition)/call die", """
                    // CraftBukkit start
                    // this.world.createExplosion(this, this.locX, this.locY, this.locZ, 1.0F, false, this.world.getGameRules().getBoolean("mobGriefing"));
                    ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), 1.0F, false);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        this.world.createExplosion(this, this.locX, this.locY, this.locZ, event.getRadius(), event.getFire(), this.world.getGameRules().getBoolean("mobGriefing"));
                    }
                    // CraftBukkit end
        """);
    }
}
