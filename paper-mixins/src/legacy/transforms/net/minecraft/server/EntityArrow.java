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
        import org.bukkit.event.entity.EntityCombustEvent;
        import org.bukkit.event.player.PlayerPickupArrowEvent;
        // CraftBukkit end
        """);
        //? if >= 1.12.2 {
        source.replace("after EntityArrow/g", "after EntityArrow/au", """
            public int h; // PAIL: private->public
            public int at; // PAIL: private->public
            public int au; // PAIL: private->public
        """);
        source.insert("after EntityArrow/knockbackStrength", """

            // Spigot Start
            @Override
            public void inactiveTick()
            {
                if ( this.inGround )
                {
                    this.ax += 1; // Despawn counter. First int after shooter
                }
                super.inactiveTick();
            }
            // Spigot End
        """);
        //?} else {
        /*source.insert("before EntityArrow/<init>(World)", """
            // Spigot Start
            @Override
            public void inactiveTick()
            {
                if ( this.inGround )
                {
                    this.ax += 1; // Despawn counter. First int after shooter
                }
                super.inactiveTick();
            }
            // Spigot End

        """);
        *///?}
        source.insert("before EntityArrow/<init>(World, EntityLiving)/if", """
                this.projectileSource = (LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        """);
        source.replace(
            //? if >= 1.12.2 {
            "before EntityArrow/B_()/if [7/16]", "before EntityArrow/B_()/call die",
            //?} else {
            /*"before EntityArrow/A_()/if [7/16]", "before EntityArrow/A_()/call die",
            *///?}
            """
                        if (this.ax >= (fromPlayer != PickupStatus.DISALLOWED ? world.spigotConfig.arrowDespawnRate : world.paperConfig.nonPlayerArrowDespawnRate)) { // Spigot - First int after shooter // Paper
        """);
        source.insert(
            //? if >= 1.12.2 {
            "after EntityArrow/B_()/if [10/16]",
            //?} else {
            /*"after EntityArrow/A_()/if [10/16]",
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
        source.replace("after EntityArrow/a(MovingObjectPosition)/entity", "before EntityArrow/a(MovingObjectPosition)/if [1/15]", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, movingobjectposition); // CraftBukkit - Call event
        """);
        source.replace("after EntityArrow/a(MovingObjectPosition)/call isBurning", "after EntityArrow/a(MovingObjectPosition)/call setOnFire", """
                        // CraftBukkit start
                        EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 5);
                        org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);
                        if (!combustEvent.isCancelled()) {
                            entity.setOnFire(combustEvent.getDuration());
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityArrow/d(EntityHuman)/flag", """
                    // CraftBukkit start
                    ItemStack itemstack = this.j(); // PAIL: rename
                    EntityItem item = new EntityItem(this.world, this.locX, this.locY, this.locZ, itemstack);
                    if (this.fromPlayer == PickupStatus.ALLOWED && entityhuman.inventory.canHold(itemstack) > 0) {
                        PlayerPickupArrowEvent event = new PlayerPickupArrowEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), new org.bukkit.craftbukkit.entity.CraftItem(this.world.getServer(), this, item), (org.bukkit.entity.Arrow) this.getBukkitEntity());
                        // event.setCancelled(!entityhuman.canPickUpLoot); TODO
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                    }
        """);
        source.replace("EntityArrow/d(EntityHuman)/call j", """
                    if (this.fromPlayer == EntityArrow.PickupStatus.ALLOWED && !entityhuman.inventory.pickup(item.getItemStack())) {
                        // CraftBukkit end
        """);
        source.replace("EntityArrow/a(EntityLiving, float)/call setOnFire", """
                    // CraftBukkit start - call EntityCombustEvent
                    EntityCombustEvent event = new EntityCombustEvent(this.getBukkitEntity(), 100);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        this.setOnFire(event.getDuration());
                    }
                    // CraftBukkit end
        """);
    }
}
