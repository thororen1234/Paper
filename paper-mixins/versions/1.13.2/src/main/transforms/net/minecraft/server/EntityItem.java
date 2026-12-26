package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.event.entity.EntityPickupItemEvent;
        import org.bukkit.event.player.PlayerPickupItemEvent;
        // CraftBukkit end
        import org.bukkit.event.player.PlayerAttemptPickupItemEvent; // Paper
        """);
        source.replace("after EntityItem/b", "after EntityItem/age", """
            public int age; // PAIL
        """);
        source.insert("before EntityItem/e", """
            public boolean canMobPickup = true; // Paper
        """);
        source.insert("after EntityItem/a", """
            private int lastTick = MinecraftServer.currentTick - 1; // CraftBukkit
        """);
        source.replace("after EntityItem/tick()/call tick", "after EntityItem/tick()/if [2/13]", """
                    // CraftBukkit start - Use wall time for pickup and despawn timers
                    int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                    if (this.pickupDelay != 32767) this.pickupDelay -= elapsedTicks;
                    this.pickupDelay = Math.max(0, this.pickupDelay); // Paper - don't go below 0
                    if (this.age != -32768) this.age += elapsedTicks;
                    this.lastTick = MinecraftServer.currentTick;
                    // CraftBukkit end
        """);
        source.insert("before EntityItem/tick()/if [11/14]", """
                    /* Craftbukkit start - moved up
        """);
        source.insert("after EntityItem/tick()/if [10/13]", """
                    // Craftbukkit end */
        """);
        source.replace("EntityItem/tick()/greater_than_equal", """
                    if (!this.world.isClientSide && this.age >= world.spigotConfig.itemDespawnRate) { // Spigot
                        // CraftBukkit start - fire ItemDespawnEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callItemDespawnEvent(this).isCancelled()) {
                            this.age = 0;
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityItem/tick()", """

            // Spigot start - copied from above
            @Override
            public void inactiveTick() {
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
        source.replace("head EntityItem/v()", "after EntityItem/v()/iterator", """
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
        source.insert("before EntityItem/damageEntity(DamageSource, float)/call aA", """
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
        source.insert("head EntityItem/setItemStack(ItemStack)", """
                com.google.common.base.Preconditions.checkArgument(!itemstack.isEmpty(), "Cannot drop air"); // CraftBukkit
        """);
        source.insert("tail EntityItem/setItemStack(ItemStack)", """
                this.getDataWatcher().markDirty(EntityItem.b); // CraftBukkit - SPIGOT-4591, must mark dirty
        """);
        source.replace("before EntityItem/k()", "head EntityItem/k()/block", """
            @Nullable public UUID getOwner() { return k(); } // Paper - OBFHELPER
            @Nullable public UUID k() { // Paper
        """);
        source.insert("before EntityItem/b(UUID)", """
            public void setOwner(@Nullable UUID owner) { b(owner); } // Paper - OBFHELPER
        """);
        source.replace("before EntityItem/l()", "head EntityItem/l()/block", """
            @Nullable public UUID getThrower() { return l(); } // Paper - OBFHELPER
            @Nullable public UUID l() { // Paper
        """);
        source.insert("before EntityItem/c(UUID)", """
            public void setThrower(@Nullable UUID thrower) { c(thrower); } // Paper - OBFHELPER
        """);
        source.replace("after EntityItem/t()/call p", "tail EntityItem/t()", """
                this.age = world.spigotConfig.itemDespawnRate - 1; // Spigot
        """);
    }
}
