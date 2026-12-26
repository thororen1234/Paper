package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemEntity/call nextFloat", """
            public boolean canMobPickup = true; // Paper - Item#canEntityPickup
            private int despawnRate = -1; // Paper - Alternative item-despawn-rate
            public net.kyori.adventure.util.TriState frictionState = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Friction API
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

                if (!this.level().isClientSide() && this.age >= this.despawnRate) {// Paper - Alternative item-despawn-rate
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
        source.replace("ItemEntity/tick()/call discard [1/2]", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ItemEntity/tick()/call getId", """
                    if (this.onGround() && !(this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-5F) && (this.tickCount + this.getId()) % 4 != 0) { // Paper - Diff on change; ActivationRange immunity
        """);
        source.replace("ItemEntity/tick()/call onGround [2/3]", """
                        // Paper start - Friction API
                        if (this.frictionState == net.kyori.adventure.util.TriState.FALSE) {
                            groundFriction = 1F;
                        } else if (this.onGround()) {
                        // Paper end - Friction API
        """);
        source.replace("before ItemEntity/tick()/greater_than_equal", "after ItemEntity/tick()/call discard [2/2]", """
                    if (!this.level().isClientSide() && this.age >= this.despawnRate) { // Spigot // Paper - Alternative item-despawn-rate
                        // CraftBukkit start - fire ItemDespawnEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callItemDespawnEvent(this).isCancelled()) {
                            this.age = 0;
                            return;
                        }
                        // CraftBukkit end
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ItemEntity/mergeWithNeighbours()/call level", "            double radius = this.level().spigotConfig.itemMerge; // Spigot\n");
        } else {
            source.insert("before ItemEntity/mergeWithNeighbours()/call level", """
                        double radius = this.level().paperConfig().entities.behavior.mergeRadius.item; // Spigot
            """);
        }
        source.replace("ItemEntity/mergeWithNeighbours()/call inflate", """
                        .getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(radius, this.level().paperConfig().entities.behavior.onlyMergeItemsHorizontally ? 0 : radius - 0.5D, radius), other -> other != this && other.isMergable())) { // Spigot // Paper - configuration to only merge items horizontally
        """);
        source.insert("before ItemEntity/mergeWithNeighbours()/call tryToMerge", """
                            // Paper start - Fix items merging through walls
                            if (this.level().paperConfig().fixes.fixItemsMergingThroughWalls) {
                                if (this.level().clipDirect(this.position(), entity.position(),
                                    net.minecraft.world.phys.shapes.CollisionContext.of(this)) == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                                    continue;
                                }
                            }
                            // Paper end - Fix items merging through walls
        """);
        if (source.version().equals("26.3")) {
            source.replace("ItemEntity/isMergable()/call isAlive", """
                    return this.isAlive() && this.pickupDelay != 32767 && this.age != -32768 && this.age < this.despawnRate && item.getCount() < item.getMaxStackSize(); // Paper - Alternative item-despawn-rate
            """);
        } else {
            source.replace("ItemEntity/isMergable()/int_literal", "            && this.age < this.despawnRate // Paper - Alternative item-despawn-rate\n");
        }
        source.insert("before ItemEntity/merge(ItemEntity, ItemStack, ItemEntity, ItemStack)/call merge", """
                // CraftBukkit start
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callItemMergeEvent(fromItem, toItem)) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("ItemEntity/merge(ItemEntity, ItemStack, ItemEntity, ItemStack)/call discard", """
                    fromItem.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.MERGE); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before ItemEntity/hurtServer(ServerLevel, DamageSource, float)/call markHurt", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, source, damage)) {
                    return false;
                }
                // CraftBukkit end
        """);
        source.replace("ItemEntity/hurtServer(ServerLevel, DamageSource, float)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("after ItemEntity/addAdditionalSaveData(ValueOutput)/if", """
                // Paper start - Friction API
                if (this.frictionState != net.kyori.adventure.util.TriState.NOT_SET) {
                    output.putString("Paper.FrictionState", this.frictionState.toString());
                }
                // Paper end - Friction API
        """);
        source.insert("before ItemEntity/readAdditionalSaveData(ValueInput)/call isEmpty", """
                // Paper start - Friction API
                input.getString("Paper.FrictionState").ifPresent(frictionState -> {
                    try {
                        this.frictionState = net.kyori.adventure.util.TriState.valueOf(frictionState);
                    } catch (Exception ignored) {
                        com.mojang.logging.LogUtils.getLogger().error("Unknown friction state {} for {}", frictionState, this);
                    }
                });
                // Paper end - Friction API
        """);
        source.replace("ItemEntity/readAdditionalSaveData(ValueInput)/call discard", "            this.discard(null); // CraftBukkit - add Bukkit remove cause\n");
        if (source.version().equals("26.3")) {
            source.insert("before ItemEntity/playerTouch(Player)/call add", """
                        // CraftBukkit start - fire PlayerPickupItemEvent
                        int canHold = player.getInventory().canHold(itemStack);
                        int remaining = orgCount - canHold;
                        boolean flyAtPlayer = false; // Paper

                        // Paper start - PlayerAttemptPickupItemEvent
                        if (this.pickupDelay <= 0) {
                            org.bukkit.event.player.PlayerAttemptPickupItemEvent attemptEvent = new org.bukkit.event.player.PlayerAttemptPickupItemEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                            this.level().getCraftServer().getPluginManager().callEvent(attemptEvent);

                            flyAtPlayer = attemptEvent.getFlyAtPlayer();
                            if (attemptEvent.isCancelled()) {
                                if (flyAtPlayer) {
                                    player.take(this, orgCount);
                                }

                                return;
                            }
                        }

                        if (this.pickupDelay <= 0 && canHold > 0) {
                            itemStack.setCount(canHold);
                            // Call legacy event
                            org.bukkit.event.player.PlayerPickupItemEvent playerEvent = new org.bukkit.event.player.PlayerPickupItemEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                            playerEvent.setCancelled(!playerEvent.getPlayer().getCanPickupItems());
                            this.level().getCraftServer().getPluginManager().callEvent(playerEvent);
                            flyAtPlayer = playerEvent.getFlyAtPlayer(); // Paper
                            if (playerEvent.isCancelled()) {
                                itemStack.setCount(orgCount); // SPIGOT-5294 - restore count
                                // Paper start
                                if (flyAtPlayer) {
                                    player.take(this, orgCount);
                                }
                                // Paper end
                                return;
                            }

                            // Call newer event afterwards
                            org.bukkit.event.entity.EntityPickupItemEvent entityEvent = new org.bukkit.event.entity.EntityPickupItemEvent(player.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                            entityEvent.setCancelled(!entityEvent.getEntity().getCanPickupItems());
                            this.level().getCraftServer().getPluginManager().callEvent(entityEvent);
                            if (entityEvent.isCancelled()) {
                                itemStack.setCount(orgCount); // SPIGOT-5294 - restore count
                                return;
                            }

                            // Update the ItemStack if it was changed in the event
                            ItemStack current = this.getItem();
                            if (!itemStack.equals(current)) {
                                itemStack = current;
                            } else {
                                itemStack.setCount(canHold + remaining); // = i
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
            source.insert("before ItemEntity/playerTouch(Player)/call take", "                if (flyAtPlayer) // Paper - PlayerPickupItemEvent\n");
        } else {
            source.replace("ItemEntity/playerTouch(Player)/call add", """
                        // CraftBukkit start - fire PlayerPickupItemEvent
                        int canHold = player.hasInfiniteMaterials() ? orgCount : player.getInventory().canHold(itemStack); // Paper - Fix creative players not picking up items with a full inventory
                        int remaining = orgCount - canHold;
                        boolean flyAtPlayer = false; // Paper
                        boolean noRoom = false; // Paper - Fix a full inventory saving a -1 pickup delay

                        // Paper start - PlayerAttemptPickupItemEvent
                        if (this.pickupDelay <= 0) {
                            org.bukkit.event.player.PlayerAttemptPickupItemEvent attemptEvent = new org.bukkit.event.player.PlayerAttemptPickupItemEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                            this.level().getCraftServer().getPluginManager().callEvent(attemptEvent);

                            flyAtPlayer = attemptEvent.getFlyAtPlayer();
                            if (attemptEvent.isCancelled()) {
                                if (flyAtPlayer) {
                                    player.take(this, orgCount);
                                }

                                return;
                            }
                        }

                        if (this.pickupDelay <= 0 && canHold > 0) {
                            itemStack.setCount(canHold);
                            // Call legacy event
                            org.bukkit.event.player.PlayerPickupItemEvent playerEvent = new org.bukkit.event.player.PlayerPickupItemEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                            playerEvent.setCancelled(!playerEvent.getPlayer().getCanPickupItems());
                            this.level().getCraftServer().getPluginManager().callEvent(playerEvent);
                            flyAtPlayer = playerEvent.getFlyAtPlayer(); // Paper
                            if (playerEvent.isCancelled()) {
                                itemStack.setCount(orgCount); // SPIGOT-5294 - restore count
                                // Paper start
                                if (flyAtPlayer) {
                                    player.take(this, orgCount);
                                }
                                // Paper end
                                return;
                            }

                            // Call newer event afterwards
                            org.bukkit.event.entity.EntityPickupItemEvent entityEvent = new org.bukkit.event.entity.EntityPickupItemEvent(player.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                            entityEvent.setCancelled(!entityEvent.getEntity().getCanPickupItems());
                            this.level().getCraftServer().getPluginManager().callEvent(entityEvent);
                            if (entityEvent.isCancelled()) {
                                itemStack.setCount(orgCount); // SPIGOT-5294 - restore count
                                return;
                            }

                            // Update the ItemStack if it was changed in the event
                            ItemStack current = this.getItem();
                            if (!itemStack.equals(current)) {
                                itemStack = current;
                            } else {
                                itemStack.setCount(canHold + remaining); // = i
                            }

                            // Possibly < 0; fix here so we do not have to modify code below
                            this.pickupDelay = 0;
                        } else if (this.pickupDelay == 0) {
                            // ensure that the code below isn't triggered if canHold says we can't pick the items up
                            noRoom = true; // Paper - Fix a full inventory saving a -1 pickup delay
                        }
                        // CraftBukkit end
                        // Paper end - PlayerAttemptPickupItemEvent
                        if (!noRoom && this.pickupDelay == 0 && (this.target == null || this.target.equals(player.getUUID())) && player.getInventory().add(itemStack)) { // Paper - Fix a full inventory saving a -1 pickup delay
                            if (flyAtPlayer) // Paper - PlayerPickupItemEvent
            """);
        }
        source.replace("ItemEntity/playerTouch(Player)/call discard", """
                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        if (source.version().equals("26.3")) {
            source.insert("after ItemEntity/setItem(ItemStack)/call set", """
                    this.despawnRate = this.level().paperConfig().entities.spawning.altItemDespawnRate.enabled ? this.level().paperConfig().entities.spawning.altItemDespawnRate.items.getOrDefault(itemStack.getItem(), this.level().spigotConfig.itemDespawnRate) : this.level().spigotConfig.itemDespawnRate; // Paper - Alternative item-despawn-rate
            """);
        } else {
            source.insert("after ItemEntity/setItem(ItemStack)/call set", """
                    this.despawnRate = this.level().paperConfig().entities.spawning.altItemDespawnRate.enabled ? this.level().paperConfig().entities.spawning.altItemDespawnRate.items.getOrDefault(itemStack.getItem(), this.level().paperConfig().entities.spawning.itemDespawnRate) : this.level().paperConfig().entities.spawning.itemDespawnRate; // Paper - Alternative item-despawn-rate
            """);
        }
        source.replace("ItemEntity/makeFakeItem()/access age", "        this.age = this.despawnRate - 1; // Spigot // Paper - Alternative item-despawn-rate\n");
    }
}
