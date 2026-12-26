package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityCreeper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.ExplosionPrimeEvent;
        // CraftBukkit end
        """);
        source.insert("after EntityCreeper/bn", """
            private int record = -1; // CraftBukkit
        """);
        source.replace("head EntityCreeper/die(DamageSource)", "after EntityCreeper/die(DamageSource)/call die", """
                // super.die(damagesource); // CraftBukkit - Moved to end
        """);
        source.replace("before EntityCreeper/die(DamageSource)/call getById", "before EntityCreeper/die(DamageSource)/call cp", """
                    // CraftBukkit start - Store record for now, drop in dropDeathLoot
                    // this.a(Item.getById(k), 1);
                    this.record = k;
                    // CraftBukkit end
        """);
        source.replace("after EntityCreeper/die(DamageSource)/call cq", "after EntityCreeper/die(DamageSource)/new ItemStack", """
                    // CraftBukkit start
                    // this.a(new ItemStack(Items.SKULL, 1, 4), 0.0F);
                    headDrop = new ItemStack(Items.SKULL, 1, 4);
                    // CraftBukkit end
        """);
        source.insert("after EntityCreeper/die(DamageSource)/if", """
        \s\s\s\s\s\s\s\s
                super.die(damagesource); // CraftBukkit - Moved from above
            }
        """);
        source.insert("tail EntityCreeper/die(DamageSource)", """
            // CraftBukkit start - Whole method
            @Override
            protected void dropDeathLoot(boolean flag, int i) {
                super.dropDeathLoot(flag, i);

                // Drop a music disc?
                if (this.record != -1) {
                    this.a(Item.getById(this.record), 1);
                    this.record = -1;
                }
        """);
        source.insert("after EntityCreeper/die(DamageSource)", """
            // CraftBukkit end
        """);
        source.replace("before EntityCreeper/onLightningStrike(EntityLightning)/type_cast", "tail EntityCreeper/onLightningStrike(EntityLightning)", """
                // CraftBukkit start
                if (CraftEventFactory.callCreeperPowerEvent(this, entitylightning, org.bukkit.event.entity.CreeperPowerEvent.PowerCause.LIGHTNING).isCancelled()) {
                    return;
                }

                this.setPowered(true);
            }

            public void setPowered(boolean powered) {
                if (!powered) {
                    this.datawatcher.watch(17, Byte.valueOf((byte) 0));
                } else {
                    this.datawatcher.watch(17, Byte.valueOf((byte) 1));
                }
                // CraftBukkit end
        """);
        source.replace("before EntityCreeper/cr()/multiply", "after EntityCreeper/cr()/call die", """
                    ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), this.explosionRadius * f, false);
                    this.world.getServer().getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        this.world.createExplosion(this, this.locX, this.locY, this.locZ, event.getRadius(), event.getFire(), flag);
                        this.die();
                    } else {
                        fuseTicks = 0;
                    }
                    // CraftBukkit end
        """);
    }
}
