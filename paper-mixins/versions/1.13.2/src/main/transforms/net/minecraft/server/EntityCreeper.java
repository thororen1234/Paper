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
        source.replace("after EntityCreeper/b", "after EntityCreeper/c", """
            private static final DataWatcherObject<Boolean> c = DataWatcher.a(EntityCreeper.class, DataWatcherRegistry.i);private static final DataWatcherObject<Boolean> isIgnitedDW = c; // Paper OBFHELPER
        """);
        source.replace("after EntityCreeper/bC", "after EntityCreeper/fuseTicks", """
            public int fuseTicks; // Paper - public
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
        source.insert("before EntityCreeper/dE()", """
            public void explode() { this.dE(); } // Paper - OBFHELPER
        """);
        source.replace("before EntityCreeper/dE()/assignment", "after EntityCreeper/dE()/call createEffectCloud", """
                    // CraftBukkit start
                    ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), this.explosionRadius * f, false);
                    this.world.getServer().getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        this.killed = true;
                        this.world.createExplosion(this, this.locX, this.locY, this.locZ, event.getRadius(), event.getFire(), flag);
                        this.die();
                        this.createEffectCloud();
                    } else {
                        fuseTicks = 0;
                        this.datawatcher.set(isIgnitedDW, Boolean.valueOf(false)); // Paper
                    }
                    // CraftBukkit end
        """);
        source.replace("before EntityCreeper/createEffectCloud()/if", "after EntityCreeper/createEffectCloud()/call isEmpty", """
                if (!collection.isEmpty() && !world.paperConfig.disableCreeperLingeringEffect) { // Paper
        """);
        source.insert("before EntityCreeper/createEffectCloud()/call setRadius", """
                    entityareaeffectcloud.setSource(this); // CraftBukkit
        """);
        source.insert("before EntityCreeper/dB()", """
            // Paper start
            public void setIgnited(boolean ignited) {
                if (isIgnited() != ignited) {
                    com.destroystokyo.paper.event.entity.CreeperIgniteEvent event = new com.destroystokyo.paper.event.entity.CreeperIgniteEvent((org.bukkit.entity.Creeper) getBukkitEntity(), ignited);
                    if (event.callEvent()) {
                        this.datawatcher.set(EntityCreeper.c, event.isIgnited());
                    }
                }
            }

        """);
        source.replace("head EntityCreeper/dB()", "tail EntityCreeper/dB()", """
                setIgnited(true);
                // Paper end
        """);
    }
}
