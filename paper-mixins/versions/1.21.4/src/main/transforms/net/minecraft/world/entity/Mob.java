package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Mob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Mob", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.entity.EntityRemoveEvent;
        import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.EntityTransformEvent;
        import org.bukkit.event.entity.EntityUnleashEvent;
        import org.bukkit.event.entity.EntityUnleashEvent.UnleashReason;
        // CraftBukkit end

        """);
        source.insert("before Mob/targetSelector", """
            @Nullable public net.minecraft.world.entity.ai.goal.FloatGoal goalFloat; // Paper - Allow nerfed mobs to jump and float
        """);
        source.insert("after Mob/unary_minus", """
            public boolean aware = true; // CraftBukkit
        """);
        source.insert("before Mob/registerGoals()", """
            // CraftBukkit start
            public void setPersistenceRequired(boolean persistenceRequired) {
                this.persistenceRequired = persistenceRequired;
            }
            // CraftBukkit end

        """);
        source.insert("before Mob/getMoveControl()", """
            // Paper start
            @Override
            public void inactiveTick() {
                super.inactiveTick();
                if (this.goalSelector.inactiveTick()) {
                    this.goalSelector.tick();
                }
                if (this.targetSelector.inactiveTick()) {
                    this.targetSelector.tick();
                }
            }
            // Paper end

        """);
        source.insert("head Mob/setTarget(LivingEntity)", """
                // CraftBukkit start - fire event
                this.setTarget(target, EntityTargetEvent.TargetReason.UNKNOWN, true);
            }

            public boolean setTarget(LivingEntity target, EntityTargetEvent.TargetReason reason, boolean fireEvent) {
                if (this.getTarget() == target) {
                    return false;
                }
                if (fireEvent) {
                    if (reason == EntityTargetEvent.TargetReason.UNKNOWN && this.getTarget() != null && target == null) {
                        reason = this.getTarget().isAlive() ? EntityTargetEvent.TargetReason.FORGOT_TARGET : EntityTargetEvent.TargetReason.TARGET_DIED;
                    }
                    if (reason == EntityTargetEvent.TargetReason.UNKNOWN) {
                        this.level().getCraftServer().getLogger().log(java.util.logging.Level.WARNING, "Unknown target reason, please report on the issue tracker", new Exception());
                    }
                    CraftLivingEntity ctarget = null;
                    if (target != null) {
                        ctarget = (CraftLivingEntity) target.getBukkitEntity();
                    }
                    EntityTargetLivingEntityEvent event = new EntityTargetLivingEntityEvent(this.getBukkitEntity(), ctarget, reason);
                    this.level().getCraftServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return false;
                    }

                    if (event.getTarget() != null) {
                        target = ((CraftLivingEntity) event.getTarget()).getHandle();
                    } else {
                        target = null;
                    }
                }
        """);
        source.insert("tail Mob/setTarget(LivingEntity)", """
                return true;
                // CraftBukkit end
        """);
        source.insert("before Mob/addAdditionalSaveData(CompoundTag)", """
            // CraftBukkit start - Add delegate method
            public SoundEvent getAmbientSound0() {
                return this.getAmbientSound();
            }
            // CraftBukkit end

        """);
        source.insert("tail Mob/addAdditionalSaveData(CompoundTag)", """
                compound.putBoolean("Bukkit.Aware", this.aware); // CraftBukkit
        """);
        source.replace("before Mob/readAdditionalSaveData(CompoundTag)/call setCanPickUpLoot", "after Mob/readAdditionalSaveData(CompoundTag)/access persistenceRequired", """
                // CraftBukkit start - If looting or persistence is false only use it if it was set after we started using it
                if (compound.contains("CanPickUpLoot", 99)) {
                    boolean data = compound.getBoolean("CanPickUpLoot");
                    if (isLevelAtLeast(compound, 1) || data) {
                        this.setCanPickUpLoot(data);
                    }
                }

                boolean data = compound.getBoolean("PersistenceRequired");
                if (isLevelAtLeast(compound, 1) || data) {
                    this.persistenceRequired = data;
                }
                // CraftBukkit end
        """);
        source.replace("Mob/readAdditionalSaveData(CompoundTag)/call of", """
                    this.lootTable = Optional.ofNullable(ResourceLocation.tryParse(compound.getString("DeathLootTable"))).map((rs) -> ResourceKey.create(Registries.LOOT_TABLE, rs)); // Paper - Validate ResourceLocation
        """);
        source.insert("tail Mob/readAdditionalSaveData(CompoundTag)", """
                // CraftBukkit start
                if (compound.contains("Bukkit.Aware")) {
                    this.aware = compound.getBoolean("Bukkit.Aware");
                }
                // CraftBukkit end
        """);
        source.insert("before Mob/aiStep()/call pickUpItem", """
                            // Paper start - Item#canEntityPickup
                            if (!itemEntity.canMobPickup) {
                                continue;
                            }
                            // Paper end - Item#canEntityPickup
        """);
        source.replace("Mob/pickUpItem(ServerLevel, ItemEntity)/call copy", """
                ItemStack itemStack = this.equipItemIfPossible(level, item.copy(), entity); // CraftBukkit - add item
        """);
        source.replace("Mob/pickUpItem(ServerLevel, ItemEntity)/call discard", """
                        entity.discard(EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("head Mob/equipItemIfPossible(ServerLevel, ItemStack)", """
                // CraftBukkit start - add item
                return this.equipItemIfPossible(level, stack, null);
            }

            public ItemStack equipItemIfPossible(ServerLevel level, ItemStack stack, ItemEntity entity) {
                // CraftBukkit end
        """);
        source.replace("Mob/equipItemIfPossible(ServerLevel, ItemStack)/call canHoldItem", """
                // CraftBukkit start
                boolean canPickup = canReplaceCurrentItem && this.canHoldItem(stack);
                if (entity != null) {
                    canPickup = !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entity, 0, !canPickup).isCancelled();
                }
                if (canPickup) {
                    // CraftBukkit end
        """);
        source.insert("before Mob/equipItemIfPossible(ServerLevel, ItemStack)/use level", """
                        this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after Mob/equipItemIfPossible(ServerLevel, ItemStack)/use level", """
                        this.forceDrops = false; // CraftBukkit
        """);
        source.replace("after Mob/checkDespawn()/use Difficulty", "before Mob/checkDespawn()/logical_complement", """
                    this.discard(EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("Mob/checkDespawn()/use Entity", """
                    Entity nearestPlayer = this.level().findNearbyPlayer(this, -1.0, EntitySelector.PLAYER_AFFECTS_SPAWNING); // Paper - Affects Spawning API
        """);
        source.replace("before Mob/checkDespawn()/d", "after Mob/checkDespawn()/less_than", """
                        // Paper start - Configurable despawn distances
                        final io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DespawnRangePair despawnRangePair = this.level().paperConfig().entities.spawning.despawnRanges.get(this.getType().getCategory());
                        final io.papermc.paper.configuration.type.DespawnRange.Shape shape = this.level().paperConfig().entities.spawning.despawnRangeShape;
                        final double dy = Math.abs(nearestPlayer.getY() - this.getY());
                        final double dySqr = Math.pow(dy, 2);
                        final double dxSqr = Math.pow(nearestPlayer.getX() - this.getX(), 2);
                        final double dzSqr = Math.pow(nearestPlayer.getZ() - this.getZ(), 2);
                        final double distanceSquared = dxSqr + dzSqr + dySqr;
                        // Despawn if hard/soft limit is exceeded
                        if (despawnRangePair.hard().shouldDespawn(shape, dxSqr, dySqr, dzSqr, dy) && this.removeWhenFarAway(distanceSquared)) {
                            this.discard(EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
                         }

                        if (despawnRangePair.soft().shouldDespawn(shape, dxSqr, dySqr, dzSqr, dy)) {
                            if (this.noActionTime > 600 && this.random.nextInt(800) == 0 && this.removeWhenFarAway(distanceSquared)) {
                                this.discard(EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
                            }
                        } else {
                            // Paper end - Configurable despawn distances
        """);
        source.insert("before Mob/serverAiStep()/call get", """
                // Paper start - Allow nerfed mobs to jump and float
                if (!this.aware) {
                    if (goalFloat != null) {
                        if (goalFloat.canUse()) goalFloat.tick();
                        this.getJumpControl().tick();
                    }
                    return;
                }
                // Paper end - Allow nerfed mobs to jump and float
        """);
        source.insert("head Mob/setItemSlot(EquipmentSlot, ItemStack)/block", """
                // Paper start - Fix silent equipment change
                setItemSlot(slot, stack, false);
            }

            @Override
            public void setItemSlot(EquipmentSlot slot, ItemStack stack, boolean silent) {
                // Paper end - Fix silent equipment change
        """);
        source.replace("Mob/setItemSlot(EquipmentSlot, ItemStack)/access handItems", """
                        this.onEquipItem(slot, this.handItems.set(slot.getIndex(), stack), stack, silent); // Paper - Fix silent equipment change
        """);
        source.replace("Mob/setItemSlot(EquipmentSlot, ItemStack)/access armorItems", """
                        this.onEquipItem(slot, this.armorItems.set(slot.getIndex(), stack), stack, silent); // Paper - Fix silent equipment change
        """);
        source.replace("Mob/setItemSlot(EquipmentSlot, ItemStack)/use itemStack", """
                        this.onEquipItem(slot, itemStack, stack, silent); // Paper - Fix silent equipment change
        """);
        source.insert("before Mob/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)", """
            // Paper start
            protected boolean shouldSkipLoot(EquipmentSlot slot) { // method to avoid to fallback into the global mob loot logic (i.e fox)
                return false;
            }
            // Paper end

        """);
        source.insert("before Mob/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/itemBySlot", """
                    if (this.shouldSkipLoot(equipmentSlot)) continue; // Paper
        """);
        source.insert("before Mob/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/access EMPTY", """
                            if (this.clearEquipmentSlots) { // Paper
        """);
        source.insert("after Mob/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/access EMPTY", """
                            // Paper start
                            } else {
                                this.clearedEquipmentSlots.add(equipmentSlot);
                            }
                            // Paper end
        """);
        source.insert("before Mob/convertTo(EntityType<T>, ConversionParams, EntitySpawnReason, ConversionParams.AfterConversion<T>)/call isRemoved", """
                return this.convertTo(entityType, conversionParams, spawnReason, afterConversion, EntityTransformEvent.TransformReason.UNKNOWN, CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            @Nullable
            public <T extends Mob> T convertTo(
                EntityType<T> entityType, ConversionParams conversionParams, EntitySpawnReason spawnReason, ConversionParams.AfterConversion<T> afterConversion, EntityTransformEvent.TransformReason transformReason, CreatureSpawnEvent.SpawnReason creatureSpawnReason
            ) {
            // Paper start - entity zap event - allow cancellation of conversion post creation
                return this.convertTo(entityType, conversionParams, spawnReason, e -> { afterConversion.finalizeConversion(e); return true; }, transformReason, creatureSpawnReason);
            }
            @Nullable
            public <T extends Mob> T convertTo(
                EntityType<T> entityType, ConversionParams conversionParams, EntitySpawnReason spawnReason, ConversionParams.CancellingAfterConversion<T> afterConversion, EntityTransformEvent.TransformReason transformReason, CreatureSpawnEvent.SpawnReason creatureSpawnReason
            ) {
                // Paper end - entity zap event - allow cancellation of conversion post creation
                // CraftBukkit end
        """);
        source.replace("Mob/convertTo(EntityType<T>, ConversionParams, EntitySpawnReason, ConversionParams.AfterConversion<T>)/use afterConversion", """
                        if (!afterConversion.finalizeConversionOrCancel(mob)) return null; // Paper - entity zap event - return null if conversion was cancelled
                        // CraftBukkit start
                        if (transformReason == null) {
                            // Special handling for slime split and pig lightning
                            return mob;
                        }

                        if (CraftEventFactory.callEntityTransformEvent(this, mob, transformReason).isCancelled()) {
                            return null;
                        }
                        // CraftBukkit end
        """);
        source.replace("Mob/convertTo(EntityType<T>, ConversionParams, EntitySpawnReason, ConversionParams.AfterConversion<T>)/use serverLevel", """
                            serverLevel.addFreshEntity(mob, creatureSpawnReason); // CraftBukkit
        """);
        source.replace("Mob/convertTo(EntityType<T>, ConversionParams, EntitySpawnReason, ConversionParams.AfterConversion<T>)/call discard", """
                            this.discard(EntityRemoveEvent.Cause.TRANSFORMATION); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("head Mob/convertTo(EntityType<T>, ConversionParams, ConversionParams.AfterConversion<T>)/block", "tail Mob/convertTo(EntityType<T>, ConversionParams, ConversionParams.AfterConversion<T>)", """
                // CraftBukkit start
                return this.convertTo(entityType, coversionParams, afterConversion, EntityTransformEvent.TransformReason.UNKNOWN, CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            @Nullable
            public <T extends Mob> T convertTo(EntityType<T> entityType, ConversionParams coversionParams, ConversionParams.AfterConversion<T> afterConversion, EntityTransformEvent.TransformReason transformReason, CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
            // Paper start - entity zap event - allow cancellation of conversion post creation
                return this.convertTo(entityType, coversionParams, e -> { afterConversion.finalizeConversion(e); return true; }, transformReason, creatureSpawnReason);
            }
            @Nullable
            public <T extends Mob> T convertTo(EntityType<T> entityType, ConversionParams coversionParams, ConversionParams.CancellingAfterConversion<T> afterConversion, EntityTransformEvent.TransformReason transformReason, CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
            // Paper start - entity zap event - allow cancellation of conversion post creation
                return this.convertTo(entityType, coversionParams, EntitySpawnReason.CONVERSION, afterConversion, transformReason, creatureSpawnReason);
                // CraftBukkit end
        """);
        source.replace("Mob/startRiding(Entity, boolean)/call dropLeash", """
                    // Paper start - Expand EntityUnleashEvent
                    EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.UNKNOWN, true);
                    if (!event.callEvent()) {
                        return flag;
                    }
                    if (event.isDropLeash()) {
                        this.dropLeash();
                    } else {
                        this.removeLeash();
                    }
                    // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("Mob/doHurtTarget(ServerLevel, Entity)/divide", """
                            knockback * 0.5F, Mth.sin(this.getYRot() * (float) (Math.PI / 180.0)), -Mth.cos(this.getYRot() * (float) (Math.PI / 180.0)), this, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.ENTITY_ATTACK // CraftBukkit // Paper - knockback events
        """);
    }
}
