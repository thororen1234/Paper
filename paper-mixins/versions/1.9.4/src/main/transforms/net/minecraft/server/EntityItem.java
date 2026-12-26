package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        import org.bukkit.event.player.PlayerPickupItemEvent; // CraftBukkit
        """);
        source.insert("after EntityItem/a", """
            private int lastTick = MinecraftServer.currentTick; // CraftBukkit
        """);
        source.insert("after EntityItem/<init>(World, double, double, double, ItemStack)/call this", """
                // CraftBukkit start - Can't set null items in the datawatcher
                if (itemstack == null || itemstack.getItem() == null) {
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("before EntityItem/playStepSound()", """
            static int uglyHack = 1; // Paper - MC-99914 - ensure EntityItem loads before EntityPotion
        """);
        source.replace("after EntityItem/m()/call m", "after EntityItem/m()/if [2/9]", """
                    // CraftBukkit start - Use wall time for pickup and despawn timers
                    int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                    if (this.pickupDelay != 32767) this.pickupDelay -= elapsedTicks;
                    if (this.age != -32768) this.age += elapsedTicks;
                    this.lastTick = MinecraftServer.currentTick;
                    // CraftBukkit end
        """);
        source.insert("before EntityItem/m()/if [8/9]", """
                    /* Craftbukkit start - moved up
        """);
        source.insert("after EntityItem/m()/if [8/9]", """
                    // Craftbukkit end */
        """);
        source.replace("after EntityItem/m()/call aj", "after EntityItem/m()/greater_than_equal", """
                    if (!this.world.isClientSide && this.age >= world.spigotConfig.itemDespawnRate) { // Spigot
                        // CraftBukkit start - fire ItemDespawnEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callItemDespawnEvent(this).isCancelled()) {
                            this.age = 0;
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityItem/x()", """
            // Spigot start - copied from above
            @Override
            public void inactiveTick() {
                // CraftBukkit start - Use wall time for pickup and despawn timers
                int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                if (this.pickupDelay != 32767) this.pickupDelay -= elapsedTicks;
                if (this.age != -32768) this.age += elapsedTicks;
                this.lastTick = MinecraftServer.currentTick;
                // CraftBukkit end

                if (!this.world.isClientSide && this.age >= world.spigotConfig.itemDespawnRate) { // Spigot
                    // CraftBukkit start - fire ItemDespawnEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callItemDespawnEvent(this).isCancelled()) {
                        this.age = 0;
                        return;
                    }
                    // CraftBukkit end
                    this.die();
                }
            }
            // Spigot end

        """);
        source.replace("head EntityItem/x()", "after EntityItem/x()/iterator", """
                // Spigot start
                double radius = world.spigotConfig.itemMerge;
                Iterator iterator = this.world.a(EntityItem.class, this.getBoundingBox().grow(radius, radius, radius)).iterator();
                // Spigot end
        """);
        source.replace("before EntityItem/a(EntityItem)/plus_assignment", "after EntityItem/a(EntityItem)/call die", """
                                // Spigot start
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callItemMergeEvent(entityitem, this).isCancelled()) return false; // CraftBukkit
                                itemstack.count += itemstack1.count;
                                this.pickupDelay = Math.max(entityitem.pickupDelay, this.pickupDelay);
                                this.age = Math.min(entityitem.age, this.age);
                                this.setItemStack(itemstack);
                                entityitem.die();
                                // Spigot end
        """);
        source.insert("before EntityItem/damageEntity(DamageSource, float)/call ao", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.replace("before EntityItem/a(NBTTagCompound)/call createStack", "before EntityItem/a(NBTTagCompound)/equal_to", """
                // CraftBukkit start - Handle missing "Item" compounds
                if (nbttagcompound1 != null) {
                    ItemStack itemstack = ItemStack.createStack(nbttagcompound1);
                    if (itemstack != null) {
                        this.setItemStack(itemstack);
                    } else {
                        this.die();
                    }
                } else {
                    this.die();
                }
                // CraftBukkit end
        """);
        source.insert("after EntityItem/d(EntityHuman)/i", """

                    // CraftBukkit start - fire PlayerPickupItemEvent
                    int canHold = entityhuman.inventory.canHold(itemstack);
                    int remaining = itemstack.count - canHold;

                    if (this.pickupDelay <= 0 && canHold > 0) {
                        itemstack.count = canHold;
                        PlayerPickupItemEvent event = new PlayerPickupItemEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        // event.setCancelled(!entityhuman.canPickUpLoot); TODO
                        this.world.getServer().getPluginManager().callEvent(event);
                        itemstack.count = canHold + remaining;

                        if (event.isCancelled()) {
                            return;
                        }

                        // Possibly < 0; fix here so we do not have to modify code below
                        this.pickupDelay = 0;
                    }
                    // CraftBukkit end
        """);
    }
}
