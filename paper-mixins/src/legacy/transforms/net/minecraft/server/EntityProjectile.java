package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail EntityProjectile/<init>(World, EntityLiving)", """
                this.projectileSource = (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        """);
        //? if >= 1.12.2 {
        source.replace("EntityProjectile/B_()/access shooter", """
                        } else if (this.shooter != null && this.ticksLived < 2 && this.d == null && this.shooter == entity1) { // CraftBukkit - MC-88491
        """);
        source.insert("before EntityProjectile/B_()/if [15/18]",
        //?} else {
        /*source.replace("EntityProjectile/A_()/access shooter", """
                        } else if (this.shooter != null && this.ticksLived < 2 && this.c == null && this.shooter == entity1) { // CraftBukkit - MC-88491
        """);
        source.insert("before EntityProjectile/A_()/if [15/18]",
        *///?}
            """
                // Paper start - Call ProjectileCollideEvent
                if (movingobjectposition != null && movingobjectposition.entity != null) {
                    com.destroystokyo.paper.event.entity.ProjectileCollideEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileCollideEvent(this, movingobjectposition);
                    if (event.isCancelled()) {
                        movingobjectposition = null;
                    }
                }
                // Paper end

        """);
        source.insert(
            //? if >= 1.12.2 {
            "tail EntityProjectile/B_()/block [21/28]",
            //?} else {
            /*"tail EntityProjectile/A_()/block [21/28]",
            *///?}
            """
                        // CraftBukkit start
                        if (this.dead) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, movingobjectposition);
                        }
                        // CraftBukkit end
        """);
        //? if >= 1.12.2 {
        source.insert("after EntityProjectile/a(NBTTagCompound)/if [2/2]", """
                if (this instanceof EntityEnderPearl && this.world != null && this.world.paperConfig.disableEnderpearlExploit) { this.shooterName = null; } // Paper - Don't store shooter name for pearls to block enderpearl travel exploit
        """);
        //?}
    }
}
