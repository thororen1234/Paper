package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.entity.LivingEntity;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.player.PlayerPickupArrowEvent;
        // CraftBukkit end
        """);
        source.replace("after EntityArrow/shooter", "before EntityArrow/aB", """
            public int despawnCounter; // PAIL
        """);
        source.insert("after EntityArrow/knockbackStrength", """

            // Spigot Start
            @Override
            public void inactiveTick()
            {
                if ( this.inGround )
                {
                    this.despawnCounter += 1;
                }
                super.inactiveTick();
            }
            // Spigot End
        """);
        source.insert("after EntityArrow/a(Entity, float, float, float, float, float)/type_cast", """
                if (!entity.world.paperConfig.disableRelativeProjectileVelocity) { // Paper - allow disabling relative velocity
        """);
        source.replace("after EntityArrow/a(Entity, float, float, float, float, float)/if", "tail EntityArrow/a(Entity, float, float, float, float, float)", """
                } // Paper - allow disabling relative velocity
        """);
        source.insert("before EntityArrow/tick()/if [13/17]", """
                    // Paper start - Call ProjectileCollideEvent
                    // TODO: flag - noclip - call cancelled?
                    if (movingobjectposition != null && movingobjectposition.entity != null) {
                        com.destroystokyo.paper.event.entity.ProjectileCollideEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileCollideEvent(this, movingobjectposition);
                        if (event.isCancelled()) {
                            movingobjectposition = null;
                        }
                    }
                    // Paper end

        """);
        source.replace("before EntityArrow/f()/if", "before EntityArrow/f()/call die", """
                if (this.despawnCounter >= (fromPlayer == PickupStatus.CREATIVE_ONLY ? world.paperConfig.creativeArrowDespawnRate : (fromPlayer == PickupStatus.DISALLOWED ? world.paperConfig.nonPlayerArrowDespawnRate : world.spigotConfig.arrowDespawnRate))) { // Spigot // Paper
        """);
        source.insert("head EntityArrow/a(MovingObjectPosition)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, movingobjectposition); // CraftBukkit - Call event
        """);
        source.replace("after EntityArrow/b(MovingObjectPosition)/call isBurning", "after EntityArrow/b(MovingObjectPosition)/call setOnFire", """
                    // CraftBukkit start
                    EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 5);
                    org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);
                    if (!combustEvent.isCancelled()) {
                        entity.setOnFire(combustEvent.getDuration(), false);
                    }
                    // CraftBukkit end
        """);
        source.insert("tail EntityArrow/setShooter(Entity)", """
                this.projectileSource = entity == null ? null : (LivingEntity) entity.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("before EntityArrow/d(EntityHuman)/flag", """
                    // CraftBukkit start
                    ItemStack itemstack = this.getItemStack();
                    if (this.fromPlayer == PickupStatus.ALLOWED && !itemstack.isEmpty() && entityhuman.inventory.canHold(itemstack) > 0) {
                        EntityItem item = new EntityItem(this.world, this.locX, this.locY, this.locZ, itemstack);
                        PlayerPickupArrowEvent event = new PlayerPickupArrowEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), new org.bukkit.craftbukkit.entity.CraftItem(this.world.getServer(), this, item), (org.bukkit.entity.Arrow) this.getBukkitEntity());
                        // event.setCancelled(!entityhuman.canPickUpLoot); TODO
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                        itemstack = item.getItemStack();
                    }
        """);
        source.replace("EntityArrow/d(EntityHuman)/call pickup", """
                    if (this.fromPlayer == EntityArrow.PickupStatus.ALLOWED && !entityhuman.inventory.pickup(itemstack)) {
                        // CraftBukkit end
        """);
    }
}
