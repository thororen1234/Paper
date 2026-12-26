package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityArrow", """
        // CraftBukkit start
        import net.minecraft.world.entity.item.EntityItem;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.player.PlayerPickupArrowEvent;
        // CraftBukkit end

        """);
        source.insert("after EntityArrow/am", """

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
        source.insert("after EntityArrow/tick()/block [9/26]", """
                    if (ticksLived > 200) this.tickDespawnCounter(); // Paper - tick despawnCounter regardless after 10 seconds
        """);
        source.insert("before EntityArrow/tick()/if [14/19]", """
                        // Paper start - Call ProjectileCollideEvent
                        // TODO: flag - noclip - call cancelled?
                        if (object instanceof MovingObjectPositionEntity) {
                            com.destroystokyo.paper.event.entity.ProjectileCollideEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileCollideEvent(this, (MovingObjectPositionEntity)object);
                            if (event.isCancelled()) {
                                object = null;
                                movingobjectpositionentity = null;
                            }
                        }
                        // Paper end

        """);
        source.replace("head EntityArrow/tick()/block [18/26]", "before EntityArrow/tick()/access impulse", """
                            this.preOnHit((MovingObjectPosition) object); // CraftBukkit - projectile hit event
        """);
        source.insert("before EntityArrow/h()", """
            protected final void tickDespawnCounter() { this.h(); } // Paper - OBFHELPER
        """);
        source.replace("before EntityArrow/h()/if", "before EntityArrow/h()/call die", """
                if (this.despawnCounter >= (fromPlayer == PickupStatus.CREATIVE_ONLY ? world.paperConfig.creativeArrowDespawnRate : (fromPlayer == PickupStatus.DISALLOWED ? world.paperConfig.nonPlayerArrowDespawnRate : ((this instanceof EntityThrownTrident) ? world.spigotConfig.tridentDespawnRate : world.spigotConfig.arrowDespawnRate)))) { // Spigot // Paper - TODO: Extract this to init?
        """);
        source.replace("after EntityArrow/a(MovingObjectPositionEntity)/call isBurning", "after EntityArrow/a(MovingObjectPositionEntity)/call setOnFire", """
                    // CraftBukkit start
                    EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 5);
                    org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);
                    if (!combustEvent.isCancelled()) {
                        entity.setOnFire(combustEvent.getDuration(), false);
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityArrow/pickup(EntityHuman)/flag", """
                    // CraftBukkit start
                    ItemStack itemstack = this.getItemStack();
                    if (this.fromPlayer == PickupStatus.ALLOWED && !itemstack.isEmpty() && entityhuman.inventory.canHold(itemstack) > 0) {
                        EntityItem item = new EntityItem(this.world, this.locX(), this.locY(), this.locZ(), itemstack);
                        PlayerPickupArrowEvent event = new PlayerPickupArrowEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), new org.bukkit.craftbukkit.entity.CraftItem(this.world.getServer(), this, item), (org.bukkit.entity.AbstractArrow) this.getBukkitEntity());
                        // event.setCancelled(!entityhuman.canPickUpLoot); TODO
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                        itemstack = item.getItemStack();
                    }
        """);
        source.replace("EntityArrow/pickup(EntityHuman)/call pickup", """
                    if (this.fromPlayer == EntityArrow.PickupStatus.ALLOWED && !entityhuman.inventory.pickup(itemstack)) {
                        // CraftBukkit end
        """);
        source.insert("tail EntityArrow/getItemStack()", """
            public final ItemStack getOriginalItemStack() { return getItemStack(); }  // Paper - OBFHELPER - exists purely due to overrides all as protected and dont want to change them all
        """);
    }
}
