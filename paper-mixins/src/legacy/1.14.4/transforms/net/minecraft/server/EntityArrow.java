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
        source.insert(
            //? if >= 1.15.2 {
            "after EntityArrow/ax",
            //?} else {
            /*"after EntityArrow/aA",
            *///?}
            """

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
        source.replace("after EntityArrow/a(Entity, float, float, float, float, float)/type_cast", "tail EntityArrow/a(Entity, float, float, float, float, float)", """
                if (!entity.world.paperConfig.disableRelativeProjectileVelocity) this.setMot(this.getMot().add(entity.getMot().x, entity.onGround ? 0.0D : entity.getMot().y, entity.getMot().z)); // Paper - allow disabling relative velocity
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
        source.replace("before EntityArrow/i()/if", "before EntityArrow/i()/call die",
        //? if >= 1.15.2 {
            """
                if (this.despawnCounter >= (fromPlayer == PickupStatus.CREATIVE_ONLY ? world.paperConfig.creativeArrowDespawnRate : (fromPlayer == PickupStatus.DISALLOWED ? world.paperConfig.nonPlayerArrowDespawnRate : ((this instanceof EntityThrownTrident) ? world.spigotConfig.tridentDespawnRate : world.spigotConfig.arrowDespawnRate)))) { // Spigot // Paper - TODO: Extract this to init?
        """);
        //?} else {
        /*    """
                if (this.despawnCounter >= (fromPlayer == PickupStatus.CREATIVE_ONLY ? world.paperConfig.creativeArrowDespawnRate : (fromPlayer == PickupStatus.DISALLOWED ? world.paperConfig.nonPlayerArrowDespawnRate : world.spigotConfig.arrowDespawnRate))) { // Spigot // Paper
        """);
        *///?}
        source.insert("head EntityArrow/a(MovingObjectPosition)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, movingobjectposition); // CraftBukkit - Call event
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
        source.insert("before EntityArrow/setShooter(Entity)/if", """
                this.projectileSource = entity == null ? null : (LivingEntity) entity.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("before EntityArrow/pickup(EntityHuman)/flag",
        //? if >= 1.15.2 {
            """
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
        //?} else {
        /*    """
                    // CraftBukkit start
                    ItemStack itemstack = this.getItemStack();
                    if (this.fromPlayer == PickupStatus.ALLOWED && !itemstack.isEmpty() && entityhuman.inventory.canHold(itemstack) > 0) {
                        EntityItem item = new EntityItem(this.world, this.locX, this.locY, this.locZ, itemstack);
                        PlayerPickupArrowEvent event = new PlayerPickupArrowEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), new org.bukkit.craftbukkit.entity.CraftItem(this.world.getServer(), this, item), (org.bukkit.entity.AbstractArrow) this.getBukkitEntity());
                        // event.setCancelled(!entityhuman.canPickUpLoot); TODO
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                        itemstack = item.getItemStack();
                    }
        """);
        *///?}
        source.replace("EntityArrow/pickup(EntityHuman)/call pickup", """
                    if (this.fromPlayer == EntityArrow.PickupStatus.ALLOWED && !entityhuman.inventory.pickup(itemstack)) {
                        // CraftBukkit end
        """);
        //? if >= 1.15.2 {
        source.insert("after EntityArrow/pickup(EntityHuman)", """

            public ItemStack getOriginalItemStack() { return getItemStack(); }  // Paper - OBFHelper
        """);
        //?}
    }
}
