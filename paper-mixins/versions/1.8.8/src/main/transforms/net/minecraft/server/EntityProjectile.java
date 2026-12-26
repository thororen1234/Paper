package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityProjectile/<init>(World, EntityLiving)/call setSize", """
                this.projectileSource = (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("before EntityProjectile/t_()/if [11/13]", """
                // PaperSpigot start - Allow projectiles to fly through vanished players the shooter can't see
                if (movingobjectposition != null && movingobjectposition.entity instanceof EntityPlayer && shooter != null && shooter instanceof EntityPlayer) {
                    if (!((EntityPlayer) shooter).getBukkitEntity().canSee(((EntityPlayer) movingobjectposition.entity).getBukkitEntity())) {
                        movingobjectposition = null;
                    }
                }
                // PaperSpigot end

        """);
        source.insert("tail EntityProjectile/t_()/block [16/22]", """
                        // CraftBukkit start
                        if (this.dead) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this);
                        }
                        // CraftBukkit end
        """);
    }
}
