package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Mob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Mob", """
        // CraftBukkit start
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.entity.EntityRemoveEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.EntityTransformEvent;
        import org.bukkit.event.entity.EntityUnleashEvent;
        // CraftBukkit end

        """);
        source.insert("before Mob/targetSelector", """
            public net.minecraft.world.entity.ai.goal.@Nullable FloatGoal goalFloat; // Paper - Allow nerfed mobs to jump and float
        """);
        source.insert("after Mob/homeRadius", """
            public boolean aware = true; // CraftBukkit
            public net.kyori.adventure.util.TriState despawnInPeacefulOverride = net.kyori.adventure.util.TriState.NOT_SET; // Paper - allow changing despawnInPeaceful
        """);
        source.insert("before Mob/getMoveControl()", """
            // Paper start
            private int inactiveTickDisableCounter;

            @Override
            public void inactiveTick() {
                super.inactiveTick();
                if (!this.aware) return; // Paper - Do not tick AI for inactive unaware mobs
                final boolean isThrottled = this.level().paperConfig().entities.behavior.inactiveMobGoalSelectorThrottleRate.enabled() && inactiveTickDisableCounter++ % this.level().paperConfig().entities.behavior.inactiveMobGoalSelectorThrottleRate.intValue() != 0; // Paper - Throttle inactive goal selector ticking
                if (this.goalSelector.inactiveTick() && !isThrottled) {
                    this.goalSelector.tick();
                }
                if (this.targetSelector.inactiveTick()) {
                    this.targetSelector.tick();
                }
            }
            // Paper end

        """);
        source.replace("Mob/setTarget(LivingEntity)/call asValidTarget", """
                // CraftBukkit start - fire event
                this.setTarget(target, EntityTargetEvent.TargetReason.UNKNOWN);
            }

            public boolean setTarget(@Nullable LivingEntity target, EntityTargetEvent.@Nullable TargetReason reason) {
                LivingEntity currentTarget = this.getTargetUnchecked();
                if (Objects.equals(currentTarget, target)) {
                    return false;
                }
                LivingEntity originalTarget = target;
                target = asValidTarget(target);
                if (reason != null) {
                    if (target != originalTarget) { // target got pruned in asValidTarget
                        reason = org.bukkit.craftbukkit.event.CraftEventFactory.getForgotTargetReason(this, currentTarget, true);
                        originalTarget = target;
                    } else if (reason == EntityTargetEvent.TargetReason.FORGOT_TARGET || (reason == EntityTargetEvent.TargetReason.UNKNOWN && target == null)) { // try to get a more relevant reason
                        reason = org.bukkit.craftbukkit.event.CraftEventFactory.getForgotTargetReason(this, currentTarget, false);
                    }
                    if (reason == EntityTargetEvent.TargetReason.UNKNOWN) {
                        this.level().getCraftServer().getLogger().log(java.util.logging.Level.WARNING, "Unknown target reason, please report on the issue tracker", new Exception());
                    }
                    org.bukkit.event.entity.EntityTargetLivingEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTargetLivingEvent(this, target, reason);
                    if (event.isCancelled()) {
                        return false;
                    }

                    if (event.getTarget() != null) {
                        target = ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getTarget()).getHandle();
                        if (target != originalTarget) {
                            target = asValidTarget(target);
                        }
                    } else {
                        target = null;
                    }
                }
                this.target = target;
                return true;
                // CraftBukkit end
        """);
        source.insert("tail Mob/addAdditionalSaveData(ValueOutput)", """
                output.putBoolean("Bukkit.Aware", this.aware); // CraftBukkit
                // Paper start - allow changing despawnInPeaceful
                if (this.despawnInPeacefulOverride != net.kyori.adventure.util.TriState.NOT_SET) {
                    output.putString("Paper.DespawnInPeacefulOverride", this.despawnInPeacefulOverride.name());
                }
                // Paper end - allow changing despawnInPeaceful
        """);
        source.replace("before Mob/readAdditionalSaveData(ValueInput)/call setCanPickUpLoot", "after Mob/readAdditionalSaveData(ValueInput)/access persistenceRequired", """
                // CraftBukkit start - If looting or persistence is false only use it if it was set after we started using it
                boolean canPickUpLoot = input.getBooleanOr("CanPickUpLoot", false);
                if (isLevelAtLeast(input, 1) || canPickUpLoot) {
                    this.setCanPickUpLoot(canPickUpLoot);
                }
                boolean persistenceRequired = input.getBooleanOr("PersistenceRequired", false);
                if (isLevelAtLeast(input, 1) || persistenceRequired) {
                    this.persistenceRequired = persistenceRequired;
                }
                // CraftBukkit end
        """);
        source.insert("after Mob/readAdditionalSaveData(ValueInput)/call setNoAi", """
                this.aware = input.getBooleanOr("Bukkit.Aware", true); // CraftBukkit
                this.despawnInPeacefulOverride = input.read("Paper.DespawnInPeacefulOverride", io.papermc.paper.util.PaperCodecs.TRI_STATE_CODEC).orElse(net.kyori.adventure.util.TriState.NOT_SET); // Paper - allow changing despawnInPeaceful
        """);
        source.replace("Mob/dropFromLootTable(ServerLevel, DamageSource, boolean)/call empty", """
                this.postDeathEventTasks.add(() -> this.lootTable = Optional.empty()); // Paper
        """);
        source.insert("before Mob/aiStep()/call pickUpItem", """
                            // Paper start - Item#canEntityPickup
                            if (!entity.canMobPickup) {
                                continue;
                            }
                            // Paper end - Item#canEntityPickup
        """);
        source.replace("Mob/pickUpItem(ServerLevel, ItemEntity)/call copy", """
                ItemStack equippedWithStack = this.equipItemIfPossible(level, itemStack.copy(), entity); // CraftBukkit - add item
        """);
        source.replace("Mob/pickUpItem(ServerLevel, ItemEntity)/call discard", """
                        entity.discard(EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before Mob/equipItemIfPossible(ServerLevel, ItemStack)/call getEquipmentSlotForItem", """
                // CraftBukkit start - add item
                return this.equipItemIfPossible(level, itemStack, null);
            }

            public ItemStack equipItemIfPossible(final ServerLevel level, final ItemStack itemStack, final @Nullable ItemEntity entity) {
                // CraftBukkit end
        """);
        source.replace("after Mob/equipItemIfPossible(ServerLevel, ItemStack)/if [2/4]", "after Mob/equipItemIfPossible(ServerLevel, ItemStack)/call canHoldItem", """
                // CraftBukkit start
                boolean canPickup = canReplace && this.canHoldItem(itemStack);
                if (entity != null) {
                    canPickup = !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entity, 0, !canPickup).isCancelled();
                }
                if (canPickup) {
                    // CraftBukkit end
        """);
        source.replace("Mob/canShearEquipment(Player)/call isVehicle", """
                return !this.isVehicle() && !(this instanceof net.minecraft.world.entity.npc.villager.Villager); // Paper - Prevent shearing villager display items
        """);
        source.replace("before Mob/checkDespawn()/call getDifficulty", "after Mob/checkDespawn()/call discard [1/3]", """
                if (this.level().getDifficulty() == Difficulty.PEACEFUL && this.despawnInPeacefulOverride.toBooleanOrElse(!this.getType().isAllowedInPeaceful())) { // Paper - allow changing despawnInPeaceful
                    this.discard(EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("Mob/checkDespawn()/call getNearestPlayer", """
                    Entity player = this.level().findNearbyPlayer(this, -1.0, EntitySelector.PLAYER_AFFECTS_SPAWNING); // Paper - Affects Spawning API
        """);
        source.replace("before Mob/checkDespawn()/call distanceToSqr", "after Mob/checkDespawn()/call discard [2/3]", """
                        // Paper start - Configurable despawn distances
                        final io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DespawnRangePair despawnRangePair = this.level().paperConfig().entities.spawning.despawnRanges.get(this.getType().getCategory());
                        final io.papermc.paper.configuration.type.DespawnRange.Shape shape = this.level().paperConfig().entities.spawning.despawnRangeShape;
                        final double dy = Math.abs(player.getY() - this.getY());
                        final double dySqr = Mth.square(dy);
                        final double dxSqr = Mth.square(player.getX() - this.getX());
                        final double dzSqr = Mth.square(player.getZ() - this.getZ());
                        final double distanceSquared = dxSqr + dzSqr + dySqr;
                        // Despawn if hard/soft limit is exceeded
                        if (!isPersistent && despawnRangePair.hard().shouldDespawn(shape, dxSqr, dySqr, dzSqr, dy) && this.removeWhenFarAway(distanceSquared)) {
                            this.discard(EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("before Mob/checkDespawn()/call getNoDespawnDistance", "after Mob/checkDespawn()/less_than", """
                        if (despawnRangePair.soft().shouldDespawn(shape, dxSqr, dySqr, dzSqr, dy)) {
                            if (!isPersistent
                                && this.noActionTime > 600
                                && this.random.nextInt(800) == 0
                                && this.removeWhenFarAway(distanceSquared)) {
                                this.discard(EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
                            }
                        } else {
                            // Paper end - Configurable despawn distances
        """);
        source.insert("before Mob/serverAiStep()/call get", """
                // Paper start - Allow nerfed mobs to jump and float
                if (!this.aware) {
                    if (this.goalFloat != null) {
                        if (this.goalFloat.canUse()) this.goalFloat.tick();
                        this.getJumpControl().tick();
                    }
                    return;
                }
                // Paper end - Allow nerfed mobs to jump and float
        """);
        source.insert("after Mob/createEquipmentSlotContainer(EquipmentSlot)/anonymous/stillValid(Player)", """

                    // Paper start
                    private final List<org.bukkit.entity.HumanEntity> viewers = new java.util.ArrayList<>();
                    private int maxStackSize = MAX_STACK;

                    @Override
                    public int getMaxStackSize() {
                        return this.maxStackSize;
                    }

                    @Override
                    public List<ItemStack> getContents() {
                        return java.util.Arrays.asList(this.getTheItem());
                    }

                    @Override
                    public void onOpen(final org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                        this.viewers.add(player);
                    }

                    @Override
                    public void onClose(final org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                        this.viewers.remove(player);
                    }

                    @Override
                    public List<org.bukkit.entity.HumanEntity> getViewers() {
                        return this.viewers;
                    }

                    @Override
                    public org.bukkit.inventory.@Nullable InventoryHolder getOwner() {
                        if (Mob.this.getBukkitEntity() instanceof org.bukkit.inventory.InventoryHolder inventoryHolder) {
                            return inventoryHolder;
                        }
                        return null;
                    }

                    @Override
                    public void setMaxStackSize(final int size) {
                        this.maxStackSize = size;
                    }

                    @Override
                    public org.bukkit.Location getLocation() {
                        return Mob.this.getBukkitEntity().getLocation();
                    }
                    // Paper end
        """);
        source.insert("before Mob/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)", """
            // Paper start
            protected Set<EquipmentSlot> droppedEquipmentSlots = new java.util.HashSet<>();
            protected boolean guaranteedToDropUndamaged(EquipmentSlot slot) {
                return false;
            }
            // Paper end

        """);
        source.insert("before Mob/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/slot", "        this.droppedEquipmentSlots.clear(); // Paper\n");
        source.insert("before Mob/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/call byEquipment", """
                    // Paper start
                    if (this.guaranteedToDropUndamaged(slot)) {
                        this.spawnAtLocation(level, itemStack);
                        this.droppedEquipmentSlots.add(slot);
                        this.postDeathEventTasks.add(() -> this.setItemSlot(slot, ItemStack.EMPTY));
                        continue;
                    }
                    // Paper end
        """);
        source.replace("Mob/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/call setItemSlot", """
                            this.droppedEquipmentSlots.add(slot); // Paper
                            this.postDeathEventTasks.add(() -> this.setItemSlot(slot, ItemStack.EMPTY)); // Paper
        """);
        source.replace("Mob/dropPreservedEquipment(ServerLevel, Predicate<ItemStack>)/call isEmpty", """
                    if (!itemStack.isEmpty() && (this.deathDropItems == null || !this.droppedEquipmentSlots.contains(slot))) { // Paper - account for already dropped item in dropCustomDeathLoot to not duplicate loot
        """);
        source.replace("Mob/dropPreservedEquipment(ServerLevel, Predicate<ItemStack>)/call setItemSlot", """
                            // Paper start
                            if (this.deathDropItems != null) {
                                this.postDeathEventTasks.add(() -> this.setItemSlot(slot, ItemStack.EMPTY));
                            } else {
                                this.setItemSlot(slot, ItemStack.EMPTY);
                            }
                            // Paper end
        """);
        source.insert("before Mob/convertTo(EntityType<T>, ConversionParams, EntitySpawnReason, ConversionParams.AfterConversion<T>)/call isRemoved", """
                // Paper start - entity zap event - allow cancellation of conversion post creation
                return this.convertTo(entityType, params, spawnReason, afterConversion, EntityTransformEvent.TransformReason.UNKNOWN, CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            @Nullable
            public <T extends Mob> T convertTo(
                EntityType<T> entityType, ConversionParams params, EntitySpawnReason spawnReason, ConversionParams.AfterConversion<T> afterConversion, EntityTransformEvent.@Nullable TransformReason transformReason, CreatureSpawnEvent.@Nullable SpawnReason creatureSpawnReason
            ) {
                return this.convertTo(entityType, params, spawnReason, e -> { afterConversion.finalizeConversion(e); return true; }, transformReason, creatureSpawnReason);
            }

            @Nullable
            public <T extends Mob> T convertTo(
                EntityType<T> entityType, ConversionParams params, EntitySpawnReason spawnReason, ConversionParams.CancellingAfterConversion<T> afterConversion, EntityTransformEvent.@Nullable TransformReason transformReason, CreatureSpawnEvent.@Nullable SpawnReason creatureSpawnReason
            ) {
                // Paper end - entity zap event - allow cancellation of conversion post creation
        """);
        source.replace("Mob/convertTo(EntityType<T>, ConversionParams, EntitySpawnReason, ConversionParams.AfterConversion<T>)/call finalizeConversion", """
                if (!afterConversion.finalizeConversionOrCancel(newMob)) return null; // Paper - entity zap event - return null if conversion was cancelled
                // CraftBukkit start
                if (transformReason == null) {
                    // Special handling for slime split and pig lightning
                    return newMob;
                }

                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTransformEvent(this, newMob, transformReason).isCancelled()) {
                    return null;
                }
                // CraftBukkit end
        """);
        source.replace("Mob/convertTo(EntityType<T>, ConversionParams, EntitySpawnReason, ConversionParams.AfterConversion<T>)/call addFreshEntity", """
                    serverLevel.addFreshEntity(newMob, creatureSpawnReason); // CraftBukkit
        """);
        source.replace("Mob/convertTo(EntityType<T>, ConversionParams, EntitySpawnReason, ConversionParams.AfterConversion<T>)/call discard", """
                    this.discard(EntityRemoveEvent.Cause.TRANSFORMATION); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("Mob/convertTo(EntityType<T>, ConversionParams, ConversionParams.AfterConversion<T>)/call convertTo", """
                // Paper start - entity zap event - allow cancellation of conversion post creation
                return this.convertTo(entityType, params, afterConversion, EntityTransformEvent.TransformReason.UNKNOWN, CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            public <T extends Mob> @Nullable T convertTo(EntityType<T> entityType, ConversionParams params, ConversionParams.AfterConversion<T> afterConversion, EntityTransformEvent.@Nullable TransformReason transformReason, CreatureSpawnEvent.@Nullable SpawnReason creatureSpawnReason) {
                return this.convertTo(entityType, params, e -> { afterConversion.finalizeConversion(e); return true; }, transformReason, creatureSpawnReason);
            }

            public <T extends Mob> @Nullable T convertTo(EntityType<T> entityType, ConversionParams params, ConversionParams.CancellingAfterConversion<T> afterConversion, EntityTransformEvent.@Nullable TransformReason transformReason, CreatureSpawnEvent.@Nullable SpawnReason creatureSpawnReason) {
                return this.convertTo(entityType, params, EntitySpawnReason.CONVERSION, afterConversion, transformReason, creatureSpawnReason);
                // Paper end - entity zap event - allow cancellation of conversion post creation
        """);
        source.replace("Mob/startRiding(Entity, boolean, boolean)/call dropLeash", """
                    // Paper start - Expand EntityUnleashEvent
                    EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.UNKNOWN, true);
                    if (!event.callEvent()) {
                        return result;
                    }
                    if (event.isDropLeash()) {
                        this.dropLeash();
                    } else {
                        this.removeLeash();
                    }
                    // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("Mob/registerDebugValues(ServerLevel, DebugValueSource.Registration)/call add", """
                            goal -> goalInfo.add(new DebugGoalInfo.DebugGoal(goal.getPriority(), goal.isRunning(), goal.getGoal() instanceof final com.destroystokyo.paper.entity.ai.PaperCustomGoal<?> customGoal ? customGoal.getHandle().getClass().getSimpleName() + "*" : goal.getGoal().getClass().getSimpleName())) // Paper - display right custom goal in debugging
        """);
    }
}
