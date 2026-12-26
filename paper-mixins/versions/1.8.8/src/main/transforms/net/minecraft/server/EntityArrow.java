package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        // CraftBukkit start
        import org.bukkit.entity.LivingEntity;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.player.PlayerPickupItemEvent;
        // CraftBukkit end
        """);
        source.replace("after EntityArrow/h", "after EntityArrow/inGround", """
            public boolean inGround = false; // Spigot - private -> public
        """);
        source.insert("after EntityArrow/knockbackStrength", """

            // Spigot Start
            @Override
            public void inactiveTick()
            {
                if ( this.inGround )
                {
                    this.ar += 1; // Despawn counter. First int after shooter
                }
                super.inactiveTick();
            }
            // Spigot End
        """);
        source.insert("before EntityArrow/<init>(World, EntityLiving, EntityLiving, float, float)/instance_of", """
                this.projectileSource = (LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("before EntityArrow/<init>(World, EntityLiving, float)/if", """
                this.projectileSource = (LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        """);
        source.replace("before EntityArrow/t_()/if [7/31]", "head EntityArrow/t_()/block [8/44]", """
                        if (this.ar >= world.spigotConfig.arrowDespawnRate) { // Spigot - First int after shooter
        """);
        source.insert("before EntityArrow/t_()/if [15/31]", """
                    // PaperSpigot start - Allow arrows to fly through vanished players the shooter can't see
                    if (movingobjectposition != null && movingobjectposition.entity instanceof EntityPlayer && shooter != null && shooter instanceof EntityPlayer) {
                        if (!((EntityPlayer) shooter).getBukkitEntity().canSee(((EntityPlayer) movingobjectposition.entity).getBukkitEntity())) {
                            movingobjectposition = null;
                        }
                    }
                    // PaperSpigot end

        """);
        source.insert("before EntityArrow/t_()/if [16/31]", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this); // CraftBukkit - Call event
        """);
        source.replace("before EntityArrow/t_()/call isBurning", "after EntityArrow/t_()/call setOnFire", """
                            // CraftBukkit start - Moved damage call
                            if (movingobjectposition.entity.damageEntity(damagesource, (float) k)) {
                            if (this.isBurning() && !(movingobjectposition.entity instanceof EntityEnderman) && (!(movingobjectposition.entity instanceof EntityPlayer) || !(this.shooter instanceof EntityPlayer) || this.world.pvpMode)) { // CraftBukkit - abide by pvp setting if destination is a player
                                EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 5);
                                org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);
                                if (!combustEvent.isCancelled()) {
                                    movingobjectposition.entity.setOnFire(combustEvent.getDuration());
                                }
                                // CraftBukkit end
        """);
        source.replace("EntityArrow/t_()/call damageEntity", """
                            // if (movingobjectposition.entity.damageEntity(damagesource, (float) k)) { // CraftBukkit - moved up
        """);
        source.insert("before EntityArrow/d(EntityHuman)/flag", """
                    // CraftBukkit start
                    ItemStack itemstack = new ItemStack(Items.ARROW);
                    if (this.fromPlayer == 1 && entityhuman.inventory.canHold(itemstack) > 0) {
                        EntityItem item = new EntityItem(this.world, this.locX, this.locY, this.locZ, itemstack);

                        PlayerPickupItemEvent event = new PlayerPickupItemEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), new org.bukkit.craftbukkit.entity.CraftItem(this.world.getServer(), this, item), 0);
                        // event.setCancelled(!entityhuman.canPickUpLoot); TODO
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("tail EntityArrow", """

            // CraftBukkit start
            public boolean isInGround() {
                return inGround;
            }
            // CraftBukkit end
        """);
    }
}
