package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityItem", """
        // CraftBukkit start
        import net.minecraft.server.MinecraftServer;
        import org.bukkit.Material; // Paper
        import org.bukkit.event.entity.EntityPickupItemEvent;
        import org.bukkit.event.player.PlayerPickupItemEvent;
        // CraftBukkit end
        import org.bukkit.event.player.PlayerAttemptPickupItemEvent; // Paper

        """);
        source.insert("after EntityItem/b", """
            private int lastTick = MinecraftServer.currentTick - 1; // CraftBukkit
            public boolean canMobPickup = true; // Paper
        """);
        source.replace("after EntityItem/tick()/call tick", "after EntityItem/tick()/if [2/16]", """
                    // CraftBukkit start - Use wall time for pickup and despawn timers
                    int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                    if (this.pickupDelay != 32767) this.pickupDelay -= elapsedTicks;
                    this.pickupDelay = Math.max(0, this.pickupDelay); // Paper - don't go below 0
                    if (this.age != -32768) this.age += elapsedTicks;
                    this.lastTick = MinecraftServer.currentTick;
                    // CraftBukkit end
        """);
        source.replace("EntityItem/tick()/call c", """
                    if (!this.onGround || c(this.getMot()) > 9.999999747378752E-6D || this.ticksLived % 4 == 0) { // Paper - Ensure checking item movement is always offset from Spigot's entity activation range check
        """);
        source.insert("before EntityItem/tick()/if [15/18]", """
                    /* CraftBukkit start - moved up
        """);
        source.insert("after EntityItem/tick()/if [13/16]", """
                    // CraftBukkit end */
        """);
        source.replace("EntityItem/tick()/greater_than_equal", """
                    if (!this.world.isClientSide && this.age >= this.getDespawnRate()) { // Spigot // Paper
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

                if (!this.world.isClientSide && this.age >= this.getDespawnRate()) { // Spigot // Paper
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
        source.replace("before EntityItem/mergeNearby()/list", "before EntityItem/mergeNearby()/return", """
                    // Paper start - avoid item merge if stack size above max stack size
                    ItemStack stack = getItemStack();
                    if (stack.getCount() >= stack.getMaxStackSize()) return;
                    // Paper end
                    // Spigot start
                    double radius = world.spigotConfig.itemMerge;
                    List<EntityItem> list = this.world.a(EntityItem.class, this.getBoundingBox().grow(radius, radius, radius), (entityitem) -> {
                        // Spigot end
        """);
        source.insert("before EntityItem/mergeNearby()/expression_statement", """
                            // Paper Start - Fix items merging through walls
                                if (this.world.paperConfig.fixItemsMergingThroughWalls) {
                                    net.minecraft.world.level.RayTrace rayTrace = new net.minecraft.world.level.RayTrace(this.getPositionVector(), entityitem.getPositionVector(),
                                        net.minecraft.world.level.RayTrace.BlockCollisionOption.COLLIDER, net.minecraft.world.level.RayTrace.FluidCollisionOption.NONE, this);
                                    net.minecraft.world.phys.MovingObjectPositionBlock rayTraceResult = world.rayTrace(rayTrace);
                                    if (rayTraceResult.getType() == net.minecraft.world.phys.MovingObjectPosition.EnumMovingObjectType.BLOCK) continue;
                                }
                            // Paper End
        """);
        source.replace("EntityItem/a(EntityItem)/less_than", """
                    if (true || itemstack1.getCount() < itemstack.getCount()) { // Spigot
        """);
        source.replace("before EntityItem/a(EntityItem, ItemStack, ItemStack)/call setItemStack", "tail EntityItem/a(EntityItem, ItemStack, ItemStack)", """
                if (!itemstack2.isEmpty()) entityitem.setItemStack(itemstack2); // CraftBukkit - don't set empty stacks
        """);
        source.insert("head EntityItem/a(EntityItem, ItemStack, EntityItem, ItemStack)", """
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callItemMergeEvent(entityitem1, entityitem).isCancelled()) return; // CraftBukkit
        """);
        source.insert("before EntityItem/damageEntity(DamageSource, float)/call velocityChanged", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityItem/pickup(EntityHuman)/equal_to", """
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
                            itemstack.setCount(i); // SPIGOT-5294 - restore count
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
                            itemstack.setCount(i); // SPIGOT-5294 - restore count
                            return;
                        }

                        // Update the ItemStack if it was changed in the event
                        ItemStack current = this.getItemStack();
                        if (!itemstack.equals(current)) {
                            itemstack = current;
                        } else {
                            itemstack.setCount(canHold + remaining); // = i
                        }

                        // Possibly < 0; fix here so we do not have to modify code below
                        this.pickupDelay = 0;
                    } else if (this.pickupDelay == 0) {
                        // ensure that the code below isn't triggered if canHold says we can't pick the items up
                        this.pickupDelay = -1;
                    }
                    // CraftBukkit end

        """);
        source.replace("after EntityItem/pickup(EntityHuman)/equal_to", "after EntityItem/pickup(EntityHuman)/call receive", """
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
                this.getDataWatcher().markDirty(EntityItem.ITEM); // CraftBukkit - SPIGOT-4591, must mark dirty
        """);
        source.replace("after EntityItem/s()/call o", "tail EntityItem/s()", """
                this.age = this.getDespawnRate() - 1; // Spigot // Paper
        """);
        source.insert("after EntityItem/s()", """

            // Paper start
            public int getDespawnRate(){
                Material material = this.getItemStack().getBukkitStack().getType();
                return world.paperConfig.altItemDespawnRateMap.getOrDefault(material, world.spigotConfig.itemDespawnRate);
            }
            // Paper end
        """);
        source.insert("tail EntityItem", """

            // Paper start - fix MC-4
            public void setPositionRaw(double x, double y, double z) {
                if (com.destroystokyo.paper.PaperConfig.fixEntityPositionDesync) {
                    // encode/decode from PacketPlayOutEntity
                    x = MathHelper.floorLong(x * 4096.0D) * (1 / 4096.0D);
                    y = MathHelper.floorLong(y * 4096.0D) * (1 / 4096.0D);
                    z = MathHelper.floorLong(z * 4096.0D) * (1 / 4096.0D);
                }
                super.setPositionRaw(x, y, z);
            }
            // Paper end - fix MC-4
        """);
    }
}
