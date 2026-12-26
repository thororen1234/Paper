package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderCrystal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.ExplosionPrimeEvent;
        // CraftBukkit end
        """);
        source.replace("after EntityEnderCrystal/t_()/instance_of", "after EntityEnderCrystal/t_()/call getBlockData", """
                    // CraftBukkit start
                    if (!CraftEventFactory.callBlockIgniteEvent(this.world, i, j, k, this).isCancelled()) {
                        this.world.setTypeUpdate(new BlockPosition(i, j, k), Blocks.FIRE.getBlockData());
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityEnderCrystal/damageEntity(DamageSource, float)/assignment", """
                        // CraftBukkit start - All non-living entities need this
                        if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f)) {
                            return false;
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityEnderCrystal/damageEntity(DamageSource, float)/type_cast", """
                                // CraftBukkit start
                                ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), 6.0F, false);
                                this.world.getServer().getPluginManager().callEvent(event);
                                if (event.isCancelled()) {
                                    this.dead = false;
                                    return false;
                                }
                                this.world.createExplosion(this, this.locX, this.locY, this.locZ, event.getRadius(), event.getFire(), true);
                                // CraftBukkit end
        """);
    }
}
