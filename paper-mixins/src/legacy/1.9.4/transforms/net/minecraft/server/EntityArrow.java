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
        source.replace(
            //? if >= 1.10.2 {
            "after EntityArrow/ax", "before EntityArrow/b",
            //?} else {
            /*"after EntityArrow/aw", "before EntityArrow/b",
            *///?}
            """
            public boolean inGround; // Spigot - protected -> public
        """);
        source.insert("after EntityArrow/knockbackStrength",
        //? if >= 1.10.2 {
            """

            // Spigot Start
            @Override
            public void inactiveTick()
            {
                if ( this.inGround )
                {
                    this.ay += 1; // Despawn counter. First int after shooter
                }
                super.inactiveTick();
            }
            // Spigot End
        """);
        //?} else {
        /*    """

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
        //? if >= 1.10.2 {
        source.replace("before EntityArrow/m()/if [7/16]", "before EntityArrow/m()/call die", """
                        if (this.ay >= (fromPlayer != PickupStatus.DISALLOWED ? world.spigotConfig.arrowDespawnRate : world.paperConfig.nonPlayerArrowDespawnRate)) { // Spigot - First int after shooter // Paper
        """);
        source.insert("after EntityArrow/m()/if [10/16]",
        //?} else {
        /*source.replace("before EntityArrow/m()/if [7/15]", "before EntityArrow/m()/call die", """
                        if (this.ax >= (fromPlayer != PickupStatus.DISALLOWED ? world.spigotConfig.arrowDespawnRate : world.paperConfig.nonPlayerArrowDespawnRate)) { // Spigot - First int after shooter // Paper
        """);
        source.insert("after EntityArrow/m()/if [10/15]",
        *///?}
            """

                    // Paper start - Allow arrows to fly through vanished players the shooter can't see
                    if (movingobjectposition != null && movingobjectposition.entity instanceof EntityPlayer && shooter != null && shooter instanceof EntityPlayer) {
                        if (!((EntityPlayer) shooter).getBukkitEntity().canSee(((EntityPlayer) movingobjectposition.entity).getBukkitEntity())) {
                            movingobjectposition = null;
                        }
                    }
                    // Paper end
        """);
        source.replace("after EntityArrow/a(MovingObjectPosition)/entity", "before EntityArrow/a(MovingObjectPosition)/if [1/15]",
        //? if >= 1.10.2 {
            """
                org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, entity); // CraftBukkit - Call event // Paper - Include entity in movingobjectposition
        """);
        //?} else {
        /*    """
                org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this); // CraftBukkit - Call event
        """);
        *///?}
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
                    ItemStack itemstack = this.j(); // Paper - Use the correct item
                    if (this.fromPlayer == PickupStatus.ALLOWED && entityhuman.inventory.canHold(itemstack) > 0) {
                        EntityItem item = new EntityItem(this.world, this.locX, this.locY, this.locZ, itemstack);

                        PlayerPickupArrowEvent event = new PlayerPickupArrowEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), new org.bukkit.craftbukkit.entity.CraftItem(this.world.getServer(), this, item), (org.bukkit.entity.Arrow) this.getBukkitEntity());
                        // event.setCancelled(!entityhuman.canPickUpLoot); TODO
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("EntityArrow/d(EntityHuman)/call j", """
                    if (this.fromPlayer == EntityArrow.PickupStatus.ALLOWED && !entityhuman.inventory.pickup(itemstack)) { // Paper - Use event itemstack
        """);
        source.insert("before EntityArrow/PickupStatus", """
            // CraftBukkit start
            public boolean isInGround() {
                return inGround;
            }
            // CraftBukkit end

        """);
    }
}
