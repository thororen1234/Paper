package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail EntityProjectile/<init>(EntityTypes<?>, EntityLiving, World)", """
                this.projectileSource = (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("after EntityProjectile/a(Entity, float, float, float, float, float)/type_cast", """
                if (!entity.world.paperConfig.disableRelativeProjectileVelocity) { // Paper - allow disabling relative velocity
        """);
        source.replace("after EntityProjectile/a(Entity, float, float, float, float, float)/if", "tail EntityProjectile/a(Entity, float, float, float, float, float)", """
                } // Paper - allow disabling relative velocity
        """);
        source.replace("EntityProjectile/tick()/access shooter", """
                        } else if (this.shooter != null && this.ticksLived < 2 && this.d == null && this.shooter == entity1) { // CraftBukkit - MC-88491
        """);
        source.insert("before EntityProjectile/tick()/if [13/16]", """
                // Paper start - Call ProjectileCollideEvent
                if (movingobjectposition != null && movingobjectposition.entity != null) {
                    com.destroystokyo.paper.event.entity.ProjectileCollideEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileCollideEvent(this, movingobjectposition);
                    if (event.isCancelled()) {
                        movingobjectposition = null;
                    }
                }
                // Paper end

        """);
        source.insert("after EntityProjectile/tick()/call a", """
                        // CraftBukkit start
                        if (this.dead) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, movingobjectposition);
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityProjectile/a(NBTTagCompound)/if", """
                if (this instanceof EntityEnderPearl && this.world != null && this.world.paperConfig.disableEnderpearlExploit) { this.shooterId = null; } // Paper - Don't store shooter name for pearls to block enderpearl travel exploit
        """);
        source.insert("after EntityProjectile/getShooter()/entity", """
                    // Paper start - MC-50319 - shooter might be in another world (arrows through portals)
                    if (entity == null) {
                        for (WorldServer world : world.getMinecraftServer().getWorlds()) {
                            entity = world.getEntity(this.shooterId);
                            if (entity != null) {
                                break;
                            }
                        }
                    }
                    // Paper end
        """);
        source.replace("head EntityProjectile/getShooter()/block [4/4]", "tail EntityProjectile/getShooter()/block [4/4]", """
                        //this.shooterId = null; // Paper - don't unset shooterId
        """);
    }
}
