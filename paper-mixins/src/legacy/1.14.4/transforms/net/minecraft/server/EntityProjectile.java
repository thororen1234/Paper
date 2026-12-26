package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail EntityProjectile/<init>(EntityTypes<? extends EntityProjectile>, EntityLiving, World)", """
                this.projectileSource = (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        """);
        source.replace("before EntityProjectile/a(Entity, float, float, float, float, float)/call add", "tail EntityProjectile/a(Entity, float, float, float, float, float)", """
                if (!entity.world.paperConfig.disableRelativeProjectileVelocity) this.setMot(this.getMot().add(vec3d.x, entity.onGround ? 0.0D : vec3d.y, vec3d.z)); // Paper - allow disabling relative velocity
        """);
        source.replace("EntityProjectile/tick()/access shooter",
        //? if >= 1.15.2 {
            """
                    if (this.shooter != null && this.ticksLived < 2 && this.ap == null && this.shooter == entity) { // CraftBukkit - MC-88491
        """);
        //?} else {
        /*    """
                    if (this.shooter != null && this.ticksLived < 2 && this.as == null && this.shooter == entity) { // CraftBukkit - MC-88491
        """);
        *///?}
        source.replace("before EntityProjectile/tick()/access MISS", "before EntityProjectile/tick()/call getBlock", """
                // Paper start - Call ProjectileCollideEvent
                if (movingobjectposition instanceof MovingObjectPositionEntity) {
                    com.destroystokyo.paper.event.entity.ProjectileCollideEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileCollideEvent(this, (MovingObjectPositionEntity)movingobjectposition);
                    if (event.isCancelled()) {
                        movingobjectposition = null;
                    }
                }
                // Paper end

                if (movingobjectposition != null && movingobjectposition.getType() != MovingObjectPosition.EnumMovingObjectType.MISS) { // Paper - add null check in case cancelled
        """);
        source.insert("tail EntityProjectile/tick()/block [12/20]", """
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
        //? if < 1.15.2 {
        /*source.replace("head EntityProjectile/getShooter()/block [4/4]", "tail EntityProjectile/getShooter()/block [4/4]", """
                        //this.shooterId = null; // Paper - don't unset shooterId
        """);
        *///?}
    }
}
