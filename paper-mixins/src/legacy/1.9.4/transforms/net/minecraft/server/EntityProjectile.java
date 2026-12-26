package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail EntityProjectile/<init>(World, EntityLiving)", """
                this.projectileSource = (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        """);
        source.insert(
            //? if >= 1.10.2 {
            "before EntityProjectile/m()/if [15/18]",
            //?} else {
            /*"before EntityProjectile/m()/if [15/17]",
            *///?}
            """
                // Paper start - Allow projectiles to fly through vanished players the shooter can't see
                if (movingobjectposition != null && movingobjectposition.entity instanceof EntityPlayer && shooter != null && shooter instanceof EntityPlayer) {
                    if (!((EntityPlayer) shooter).getBukkitEntity().canSee(((EntityPlayer) movingobjectposition.entity).getBukkitEntity())) {
                        movingobjectposition = null;
                    }
                }
                // Paper end

        """);
        //? if >= 1.10.2 {
        source.insert("tail EntityProjectile/m()/block [21/28]", """
                        // CraftBukkit start
                        if (this.dead) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, movingobjectposition.entity); // Paper - include Entity in movingobjectposition
                        }
                        // CraftBukkit end
        """);
        //?} else {
        /*source.insert("tail EntityProjectile/m()/block [21/27]", """
                        // CraftBukkit start
                        if (this.dead) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this);
                        }
                        // CraftBukkit end
        """);
        *///?}
    }
}
