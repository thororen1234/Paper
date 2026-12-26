package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        // CraftBukkit start
        import org.bukkit.event.entity.EntityPickupItemEvent;
        import org.bukkit.event.player.PlayerPickupItemEvent;
        // CraftBukkit end
        import org.bukkit.event.player.PlayerAttemptPickupItemEvent; // Paper
        import com.destroystokyo.paper.HopperPusher; // Paper
        """);
        source.replace("before EntityItem", "head EntityItem", """
        // Paper start - implement HopperPusher
        public class EntityItem extends Entity implements HopperPusher {
            @Override
            public boolean acceptItem(TileEntityHopper hopper) {
                return TileEntityHopper.putDropInInventory(null, hopper, this);
            }
        // Paper end
        """);
        source.insert("before EntityItem/f", """
            public boolean canMobPickup = true; // Paper
        """);
        source.insert("after EntityItem/a", """
            private int lastTick = MinecraftServer.currentTick - 1; // CraftBukkit
        """);
        source.replace("after EntityItem/B_()/call B_", "after EntityItem/B_()/if [2/13]", """
                    if (tryPutInHopper()) return; // Paper
                    // CraftBukkit start - Use wall time for pickup and despawn timers
                    int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                    if (this.pickupDelay != 32767) this.pickupDelay -= elapsedTicks;
                    this.pickupDelay = Math.max(0, this.pickupDelay); // Paper - don't go below 0
                    if (this.age != -32768) this.age += elapsedTicks;
                    this.lastTick = MinecraftServer.currentTick;
                    // CraftBukkit end
        """);
        source.insert("before EntityItem/B_()/if [10/13]", """
                    /* Craftbukkit start - moved up
        """);
        source.insert("after EntityItem/B_()/if [10/13]", """
                    // Craftbukkit end */
        """);
        source.replace("EntityItem/B_()/greater_than_equal", """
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
                if (tryPutInHopper()) return; // Paper
                // CraftBukkit start - Use wall time for pickup and despawn timers
                int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                if (this.pickupDelay != 32767) this.pickupDelay -= elapsedTicks;
                this.pickupDelay = Math.max(0, this.pickupDelay); // Paper - don't go below 0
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
                // Paper start - avoid item merge if stack size above max stack size
                ItemStack stack = getItemStack();
                if (stack.getCount() >= stack.getMaxStackSize()) return;
                // Paper end

                // Spigot start
                double radius = world.spigotConfig.itemMerge;
                Iterator iterator = this.world.a(EntityItem.class, this.getBoundingBox().grow(radius, radius, radius)).iterator();
                // Spigot end
        """);
        source.replace("before EntityItem/a(EntityItem)/call add", "after EntityItem/a(EntityItem)/call die", """
                                // Spigot start
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callItemMergeEvent(entityitem, this).isCancelled()) return false; // CraftBukkit
                                itemstack.add(itemstack1.getCount());
                                this.pickupDelay = Math.max(entityitem.pickupDelay, this.pickupDelay);
                                this.age = Math.min(entityitem.age, this.age);
                                this.setItemStack(itemstack);
                                entityitem.die();
                                // Spigot end
        """);
        source.insert("before EntityItem/damageEntity(DamageSource, float)/call ax", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityItem/d(EntityHuman)/minus", """
                    // CraftBukkit start - fire PlayerPickupItemEvent
                    int canHold = entityhuman.inventory.canHold(itemstack);
                    int remaining = i - canHold;
                    boolean flyAtPlayer = false; // Paper

                    // Paper start
                    if (this.pickupDelay <= 0) {
                        PlayerAttemptPickupItemEvent attemptEvent = new PlayerAttemptPickupItemEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        this.world.getServer().getPluginManager().callEvent(attemptEvent);

                        flyAtPlayer = attemptEvent.getFlyAtPlayer();
                        if (attemptEvent.isCancelled()) {
                            if (flyAtPlayer) {
                                entityhuman.receive(this, i);
                            }

                            return;
                        }
                    }
                    // Paper end

                    if (this.pickupDelay <= 0 && canHold > 0) {
                        itemstack.setCount(canHold);
                        // Call legacy event
                        PlayerPickupItemEvent playerEvent = new PlayerPickupItemEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        playerEvent.setCancelled(!entityhuman.canPickUpLoot);
                        this.world.getServer().getPluginManager().callEvent(playerEvent);
                        flyAtPlayer = playerEvent.getFlyAtPlayer(); // Paper
                        if (playerEvent.isCancelled()) {
                            // Paper Start
                            if (flyAtPlayer) {
                                entityhuman.receive(this, i);
                            }
                            // Paper End
                            return;
                        }

                        // Call newer event afterwards
                        EntityPickupItemEvent entityEvent = new EntityPickupItemEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        entityEvent.setCancelled(!entityhuman.canPickUpLoot);
                        this.world.getServer().getPluginManager().callEvent(entityEvent);
                        if (entityEvent.isCancelled()) {
                            return;
                        }

                        itemstack.setCount(canHold + remaining);

                        // Possibly < 0; fix here so we do not have to modify code below
                        this.pickupDelay = 0;
                    }
                    // CraftBukkit end

        """);
        source.replace("after EntityItem/d(EntityHuman)/minus", "after EntityItem/d(EntityHuman)/call receive", """
                        // Paper Start
                        if (flyAtPlayer) {
                            entityhuman.receive(this, i);
                        }
                        // Paper End
        """);
        source.replace("after EntityItem/w()/call s", "tail EntityItem/w()", """
                this.age = world.spigotConfig.itemDespawnRate - 1; // Spigot
        """);
    }
}
