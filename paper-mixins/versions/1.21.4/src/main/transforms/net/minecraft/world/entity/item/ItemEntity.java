package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemEntity/bobOffs", """
            public boolean canMobPickup = true; // Paper - Item#canEntityPickup
            private int despawnRate = -1; // Paper - Alternative item-despawn-rate
            public net.kyori.adventure.util.TriState frictionState = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Friction API
        """);
        source.replace("head ItemEntity/<init>(Level, double, double, double, ItemStack)", "tail ItemEntity/<init>(Level, double, double, double, ItemStack)", """
                // Paper start - Don't use level random in entity constructors (to make them thread-safe)
                this(EntityType.ITEM, level);
                this.setPos(posX, posY, posZ);
                this.setDeltaMovement(this.random.nextDouble() * 0.2 - 0.1, 0.2, this.random.nextDouble() * 0.2 - 0.1);
                this.setItem(itemStack);
                // Paper end - Don't use level random in entity constructors
        """);
        source.insert("before ItemEntity/tick()", """
            // Paper start - EAR 2
            @Override
            public void inactiveTick() {
                super.inactiveTick();
                if (this.pickupDelay > 0 && this.pickupDelay != 32767) {
                    this.pickupDelay--;
                }
                if (this.age != -32768) {
                    this.age++;
                }

                if (!this.level().isClientSide && this.age >= this.despawnRate) {// Paper - Alternative item-despawn-rate
                    // CraftBukkit start - fire ItemDespawnEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callItemDespawnEvent(this).isCancelled()) {
                        this.age = 0;
                        return;
                    }
                    // CraftBukkit end
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
                }
            }
            // Paper end - EAR 2

        """);
        source.replace("after ItemEntity/tick()/call getItem", "tail ItemEntity/tick()/block [2/19]", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ItemEntity/tick()/call getId", """
                    if (!this.onGround() || this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-5F || (this.tickCount + this.getId()) % 4 == 0) { // Paper - Diff on change; ActivationRange immunity
        """);
        source.replace("after ItemEntity/tick()/f", "before ItemEntity/tick()/multiply", """
                        // Paper start - Friction API
                        if (frictionState == net.kyori.adventure.util.TriState.FALSE) {
                            f = 1F;
                        } else if (this.onGround()) {
                            // Paper end - Friction API
        """);
        source.replace("before ItemEntity/tick()/greater_than_equal", "tail ItemEntity/tick()/block [19/19]", """
                    if (!this.level().isClientSide && this.age >= this.despawnRate) { // Spigot // Paper - Alternative item-despawn-rate
                        // CraftBukkit start - fire ItemDespawnEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callItemDespawnEvent(this).isCancelled()) {
                            this.age = 0;
                            return;
                        }
                        // CraftBukkit end
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before ItemEntity/mergeWithNeighbours()/call level", """
                    double radius = this.level().spigotConfig.itemMerge; // Spigot
        """);
        source.replace("ItemEntity/mergeWithNeighbours()/neighbour", """
                        .getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(radius, this.level().paperConfig().entities.behavior.onlyMergeItemsHorizontally ? 0 : radius - 0.5D, radius), neighbour -> neighbour != this && neighbour.isMergable())) { // Spigot // Paper - configuration to only merge items horizontally
        """);
        source.insert("before ItemEntity/mergeWithNeighbours()/call tryToMerge", """
                            // Paper start - Fix items merging through walls
                            if (this.level().paperConfig().fixes.fixItemsMergingThroughWalls) {
                                if (this.level().clipDirect(this.position(), itemEntity.position(),
                                    net.minecraft.world.phys.shapes.CollisionContext.of(this)) == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                                    continue;
                                }
                            }
                            // Paper end - Fix items merging through walls
        """);
        source.replace("before ItemEntity/isMergable()/return", "tail ItemEntity/isMergable()", """
                return this.isAlive() && this.pickupDelay != 32767 && this.age != -32768 && this.age < this.despawnRate && item.getCount() < item.getMaxStackSize(); // Paper - Alternative item-despawn-rate
        """);
        source.replace("ItemEntity/tryToMerge(ItemEntity)/less_than", """
                    if (true || item1.getCount() < item.getCount()) { // Spigot
        """);
        source.insert("head ItemEntity/merge(ItemEntity, ItemStack, ItemEntity, ItemStack)", """
                // CraftBukkit start
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callItemMergeEvent(originEntity, destinationEntity)) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("ItemEntity/merge(ItemEntity, ItemStack, ItemEntity, ItemStack)/call discard", """
                    originEntity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.MERGE); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before ItemEntity/hurtServer(ServerLevel, DamageSource, float)/call markHurt", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.replace("ItemEntity/hurtServer(ServerLevel, DamageSource, float)/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("tail ItemEntity/addAdditionalSaveData(CompoundTag)", """
                // Paper start - Friction API
                if (this.frictionState != net.kyori.adventure.util.TriState.NOT_SET) {
                    compound.putString("Paper.FrictionState", this.frictionState.toString());
                }
                // Paper end - Friction API
        """);
        source.insert("after ItemEntity/readAdditionalSaveData(CompoundTag)/if [4/5]", """
                // Paper start - Friction API
                if (compound.contains("Paper.FrictionState")) {
                    String fs = compound.getString("Paper.FrictionState");
                    try {
                        frictionState = net.kyori.adventure.util.TriState.valueOf(fs);
                    } catch (Exception ignored) {
                        com.mojang.logging.LogUtils.getLogger().error("Unknown friction state {} for {}", fs, this);
                    }
                }
                // Paper end - Friction API
        """);
        source.replace("ItemEntity/readAdditionalSaveData(CompoundTag)/call discard", """
                    this.discard(null); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before ItemEntity/playerTouch(Player)/call add", """
                    // CraftBukkit start - fire PlayerPickupItemEvent
                    int canHold = entity.getInventory().canHold(item);
                    int remaining = count - canHold;
                    boolean flyAtPlayer = false; // Paper

                    // Paper start - PlayerAttemptPickupItemEvent
                    if (this.pickupDelay <= 0) {
                        org.bukkit.event.player.PlayerAttemptPickupItemEvent attemptEvent = new org.bukkit.event.player.PlayerAttemptPickupItemEvent((org.bukkit.entity.Player) entity.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        this.level().getCraftServer().getPluginManager().callEvent(attemptEvent);

                        flyAtPlayer = attemptEvent.getFlyAtPlayer();
                        if (attemptEvent.isCancelled()) {
                            if (flyAtPlayer) {
                                entity.take(this, count);
                            }

                            return;
                        }
                    }

                    if (this.pickupDelay <= 0 && canHold > 0) {
                        item.setCount(canHold);
                        // Call legacy event
                        org.bukkit.event.player.PlayerPickupItemEvent playerEvent = new org.bukkit.event.player.PlayerPickupItemEvent((org.bukkit.entity.Player) entity.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        playerEvent.setCancelled(!playerEvent.getPlayer().getCanPickupItems());
                        this.level().getCraftServer().getPluginManager().callEvent(playerEvent);
                        flyAtPlayer = playerEvent.getFlyAtPlayer(); // Paper
                        if (playerEvent.isCancelled()) {
                            item.setCount(count); // SPIGOT-5294 - restore count
                            // Paper start
                            if (flyAtPlayer) {
                                entity.take(this, count);
                            }
                            // Paper end
                            return;
                        }

                        // Call newer event afterwards
                        org.bukkit.event.entity.EntityPickupItemEvent entityEvent = new org.bukkit.event.entity.EntityPickupItemEvent(entity.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        entityEvent.setCancelled(!entityEvent.getEntity().getCanPickupItems());
                        this.level().getCraftServer().getPluginManager().callEvent(entityEvent);
                        if (entityEvent.isCancelled()) {
                            item.setCount(count); // SPIGOT-5294 - restore count
                            return;
                        }

                        // Update the ItemStack if it was changed in the event
                        ItemStack current = this.getItem();
                        if (!item.equals(current)) {
                            item = current;
                        } else {
                            item.setCount(canHold + remaining); // = i
                        }

                        // Possibly < 0; fix here so we do not have to modify code below
                        this.pickupDelay = 0;
                    } else if (this.pickupDelay == 0) {
                        // ensure that the code below isn't triggered if canHold says we can't pick the items up
                        this.pickupDelay = -1;
                    }
                    // CraftBukkit end
                    // Paper end - PlayerAttemptPickupItemEvent
        """);
        source.insert("before ItemEntity/playerTouch(Player)/call take", """
                        if (flyAtPlayer) // Paper - PlayerPickupItemEvent
        """);
        source.replace("ItemEntity/playerTouch(Player)/call discard", """
                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("tail ItemEntity/setItem(ItemStack)", """
                this.despawnRate = this.level().paperConfig().entities.spawning.altItemDespawnRate.enabled ? this.level().paperConfig().entities.spawning.altItemDespawnRate.items.getOrDefault(stack.getItem(), this.level().spigotConfig.itemDespawnRate) : this.level().spigotConfig.itemDespawnRate; // Paper - Alternative item-despawn-rate
        """);
        source.replace("before ItemEntity/makeFakeItem()/access age", "tail ItemEntity/makeFakeItem()", """
                this.age = this.despawnRate - 1; // Spigot // Paper - Alternative item-despawn-rate
        """);
    }
}
