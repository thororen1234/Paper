package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityCreeper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Iterator", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.entity.ExplosionPrimeEvent;
        // CraftBukkit end
        """);
        source.replace("EntityCreeper/d", """
            private static final DataWatcherObject<Boolean> d = DataWatcher.a(EntityCreeper.class, DataWatcherRegistry.i); private static final DataWatcherObject<Boolean> isIgnitedDW = d; // Paper OBFHELPER
        """);
        source.replace(
            //? if >= 1.15.2 {
            "after EntityCreeper/bw", "after EntityCreeper/fuseTicks",
            //?} else {
            /*"after EntityCreeper/bz", "after EntityCreeper/fuseTicks",
            *///?}
            """
            public int fuseTicks; // Paper - public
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
                this.datawatcher.set(EntityCreeper.POWERED, powered);
            }
            // CraftBukkit end
        """);
        source.replace("before EntityCreeper/explode()/assignment", "after EntityCreeper/explode()/call createEffectCloud",
        //? if >= 1.15.2 {
            """
                    // CraftBukkit start
                    ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), this.explosionRadius * f, false);
                    this.world.getServer().getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        this.killed = true;
                        this.world.createExplosion(this, this.locX(), this.locY(), this.locZ(), event.getRadius(), event.getFire(), explosion_effect);
                        this.die();
                        this.createEffectCloud();
                    } else {
                        fuseTicks = 0;
                        this.datawatcher.set(isIgnitedDW, Boolean.valueOf(false)); // Paper
                    }
                    // CraftBukkit end
        """);
        source.replace("before EntityCreeper/createEffectCloud()/if", "before EntityCreeper/createEffectCloud()/call locX",
        //?} else {
        /*    """
                    // CraftBukkit start
                    ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), this.explosionRadius * f, false);
                    this.world.getServer().getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        this.killed = true;
                        this.world.createExplosion(this, this.locX, this.locY, this.locZ, event.getRadius(), event.getFire(), explosion_effect);
                        this.die();
                        this.createEffectCloud();
                    } else {
                        fuseTicks = 0;
                        this.datawatcher.set(isIgnitedDW, Boolean.valueOf(false)); // Paper
                    }
                    // CraftBukkit end
        """);
        source.replace("before EntityCreeper/createEffectCloud()/if", "after EntityCreeper/createEffectCloud()/call isEmpty",
        *///?}
            """
                if (!collection.isEmpty() && !world.paperConfig.disableCreeperLingeringEffect) { // Paper
        """);
        source.insert("before EntityCreeper/createEffectCloud()/call setRadius", """
                    entityareaeffectcloud.setSource(this); // CraftBukkit
        """);
        source.replace("EntityCreeper/createEffectCloud()/call addEntity", """
                    this.world.addEntity(entityareaeffectcloud, CreatureSpawnEvent.SpawnReason.EXPLOSION); // CraftBukkit
        """);
        source.replace("head EntityCreeper/ignite()", "tail EntityCreeper/ignite()", """
                // Paper start
                setIgnited(true);
            }

            public void setIgnited(boolean ignited) {
                if (isIgnited() != ignited) {
                    com.destroystokyo.paper.event.entity.CreeperIgniteEvent event = new com.destroystokyo.paper.event.entity.CreeperIgniteEvent((org.bukkit.entity.Creeper) getBukkitEntity(), ignited);
                    if (event.callEvent()) {
                        this.datawatcher.set(EntityCreeper.d, event.isIgnited());
                    }
                }
                // Paper end
        """);
    }
}
