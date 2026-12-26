package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityCreeper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.ExplosionPrimeEvent;
        // CraftBukkit end
        """);
        source.replace("head EntityCreeper/die(DamageSource)", "after EntityCreeper/die(DamageSource)/call die", """
                // super.die(damagesource); // CraftBukkit - Moved to end
        """);
        source.insert("after EntityCreeper/die(DamageSource)/if [1/2]", """
                super.die(damagesource); // CraftBukkit - Moved from above
        """);
        source.replace("before EntityCreeper/onLightningStrike(EntityLightning)/call set", "tail EntityCreeper/onLightningStrike(EntityLightning)", """
                // CraftBukkit start
                if (CraftEventFactory.callCreeperPowerEvent(this, entitylightning, org.bukkit.event.entity.CreeperPowerEvent.PowerCause.LIGHTNING).isCancelled()) {
                    return;
                }

                this.setPowered(true);
        """);
        source.insert("after EntityCreeper/onLightningStrike(EntityLightning)", """

            public void setPowered(boolean powered) {
                this.datawatcher.set(EntityCreeper.b, powered);
            }
            // CraftBukkit end
        """);
        //? if >= 1.11.2 {
        source.replace("before EntityCreeper/dn()/assignment", "after EntityCreeper/dn()/call do_", """
                    // CraftBukkit start
                    ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), this.explosionRadius * f, false);
                    this.world.getServer().getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        this.aU = true;
                        this.world.createExplosion(this, this.locX, this.locY, this.locZ, event.getRadius(), event.getFire(), flag);
                        this.die();
                        this.do_();
                    } else {
                        fuseTicks = 0;
                    }
                    // CraftBukkit end
        """);
        //?} else {
        /*source.replace("before EntityCreeper/dk()/assignment", "after EntityCreeper/dk()/call die", """
                    // CraftBukkit start
                    ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), this.explosionRadius * f, false);
                    this.world.getServer().getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        this.aV = true;
                        this.world.createExplosion(this, this.locX, this.locY, this.locZ, event.getRadius(), event.getFire(), flag);
                        this.die();
                    } else {
                        fuseTicks = 0;
                    }
                    // CraftBukkit end
        """);
        *///?}
    }
}
