package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderCrystal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.ExplosionPrimeEvent;
        // CraftBukkit end
        """);
        source.replace("after EntityEnderCrystal/tick()/call isAir", "after EntityEnderCrystal/tick()/call getBlockData", """
                        // CraftBukkit start
                        if (!CraftEventFactory.callBlockIgniteEvent(this.world, blockposition, this).isCancelled()) {
                            this.world.setTypeUpdate(blockposition, Blocks.FIRE.getBlockData());
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityEnderCrystal/damageEntity(DamageSource, float)/call die", """
                        // CraftBukkit start - All non-living entities need this
                        if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f)) {
                            return false;
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityEnderCrystal/damageEntity(DamageSource, float)/type_cast",
        //? if >= 1.15.2 {
            """
                            // CraftBukkit start
                            ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), 6.0F, false);
                            this.world.getServer().getPluginManager().callEvent(event);
                            if (event.isCancelled()) {
                                this.dead = false;
                                return false;
                            }
                            this.world.createExplosion(this, this.locX(), this.locY(), this.locZ(), event.getRadius(), event.getFire(), Explosion.Effect.DESTROY);
                            // CraftBukkit end
        """);
        //?} else {
        /*    """
                            // CraftBukkit start
                            ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), 6.0F, false);
                            this.world.getServer().getPluginManager().callEvent(event);
                            if (event.isCancelled()) {
                                this.dead = false;
                                return false;
                            }
                            this.world.createExplosion(this, this.locX, this.locY, this.locZ, event.getRadius(), event.getFire(), Explosion.Effect.DESTROY);
                            // CraftBukkit end
        """);
        *///?}
    }
}
