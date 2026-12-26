package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Mob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Mob/targetSelector", """
            @Nullable public net.minecraft.world.entity.ai.goal.FloatGoal goalFloat; // Paper - Allow nerfed mobs to jump and float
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
        source.replace("Mob/readAdditionalSaveData(CompoundTag)/call of", """
                    this.lootTable = Optional.ofNullable(ResourceLocation.tryParse(nbt.getString("DeathLootTable"))).map((rs) -> ResourceKey.create(Registries.LOOT_TABLE, rs)); // Paper - Validate ResourceLocation
        """);
        source.insert("before Mob/aiStep()/call pickUpItem", """
                                // Paper start - Item#canEntityPickup
                                if (!entityitem.canMobPickup) {
                                    continue;
                                }
                                // Paper end - Item#canEntityPickup
        """);
        source.replace("Mob/checkDespawn()/use Player", """
                    Player entityhuman = this.level().findNearbyPlayer(this, -1.0D, EntitySelector.PLAYER_AFFECTS_SPAWNING); // Paper - Affects Spawning API
        """);
        source.replace("before Mob/checkDespawn()/d0", "after Mob/checkDespawn()/use j", """
                        // Paper start - Configurable despawn distances
                        final io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DespawnRangePair despawnRangePair = this.level().paperConfig().entities.spawning.despawnRanges.get(this.getType().getCategory());
                        final io.papermc.paper.configuration.type.DespawnRange.Shape shape = this.level().paperConfig().entities.spawning.despawnRangeShape;
                        final double dy = Math.abs(entityhuman.getY() - this.getY());
                        final double dySqr = Math.pow(dy, 2);
                        final double dxSqr = Math.pow(entityhuman.getX() - this.getX(), 2);
                        final double dzSqr = Math.pow(entityhuman.getZ() - this.getZ(), 2);
                        final double distanceSquared = dxSqr + dzSqr + dySqr;
                        // Despawn if hard/soft limit is exceeded
                        if (despawnRangePair.hard().shouldDespawn(shape, dxSqr, dySqr, dzSqr, dy) && this.removeWhenFarAway(distanceSquared)) {
        """);
        source.replace("after Mob/checkDespawn()/if [3/4]", "after Mob/checkDespawn()/less_than", """
                        if (despawnRangePair.soft().shouldDespawn(shape, dxSqr, dySqr, dzSqr, dy)) {
                            if (this.noActionTime > 600 && this.random.nextInt(800) == 0 && this.removeWhenFarAway(distanceSquared)) {
                                this.discard(EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
                            }
                        } else {
                        // Paper end - Configurable despawn distances
        """);
        source.replace("Mob/serverAiStep()/return", """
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
                        this.onEquipItem(slot, (ItemStack) this.handItems.set(slot.getIndex(), stack), stack, silent); // Paper - Fix silent equipment change
        """);
        source.replace("Mob/setItemSlot(EquipmentSlot, ItemStack)/access armorItems", """
                        this.onEquipItem(slot, (ItemStack) this.armorItems.set(slot.getIndex(), stack), stack, silent); // Paper - Fix silent equipment change
        """);
        source.replace("Mob/setItemSlot(EquipmentSlot, ItemStack)/use itemstack1", """
                        this.onEquipItem(slot, itemstack1, stack, silent); // Paper - Fix silent equipment change
        """);
        source.insert("before Mob/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)", """
            // Paper start
            protected boolean shouldSkipLoot(EquipmentSlot slot) { // method to avoid to fallback into the global mob loot logic (i.e fox)
                return false;
            }
            // Paper end

        """);
        source.insert("before Mob/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/itemstack", """
                    if (this.shouldSkipLoot(enumitemslot)) continue; // Paper
        """);
        source.insert("before Mob/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/access EMPTY", """
                            if (this.clearEquipmentSlots) { // Paper
        """);
        source.insert("after Mob/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/access EMPTY", """
                            // Paper start
                            } else {
                                this.clearedEquipmentSlots.add(enumitemslot);
                            }
                            // Paper end
        """);
        source.insert("after Mob/convertTo(EntityType<T>, ConversionParams, EntitySpawnReason, ConversionParams.AfterConversion<T>, EntityTransformEvent.TransformReason, CreatureSpawnEvent.SpawnReason)/use Mob", """
            // Paper start - entity zap event - allow cancellation of conversion post creation
                return this.convertTo(entitytypes, conversionparams, entityspawnreason, e -> { conversionparams_a.finalizeConversion(e); return true; }, transformReason, spawnReason);
            }
            @Nullable
            public <T extends Mob> T convertTo(EntityType<T> entitytypes, ConversionParams conversionparams, EntitySpawnReason entityspawnreason, ConversionParams.CancellingAfterConversion<T> conversionparams_a, EntityTransformEvent.TransformReason transformReason, CreatureSpawnEvent.SpawnReason spawnReason) {
            // Paper end - entity zap event - allow cancellation of conversion post creation
        """);
        source.replace("Mob/convertTo(EntityType<T>, ConversionParams, EntitySpawnReason, ConversionParams.AfterConversion<T>, EntityTransformEvent.TransformReason, CreatureSpawnEvent.SpawnReason)/use conversionparams_a", """
                        if (!conversionparams_a.finalizeConversionOrCancel(t0)) return null; // Paper - entity zap event - return null if conversion was cancelled
        """);
        source.insert("head Mob/convertTo(EntityType<T>, ConversionParams, ConversionParams.AfterConversion<T>, EntityTransformEvent.TransformReason, CreatureSpawnEvent.SpawnReason)/block", """
            // Paper start - entity zap event - allow cancellation of conversion post creation
                return this.convertTo(entitytypes, conversionparams, e -> { conversionparams_a.finalizeConversion(e); return true; }, transformReason, spawnReason);
            }
            public <T extends Mob> T convertTo(EntityType<T> entitytypes, ConversionParams conversionparams, ConversionParams.CancellingAfterConversion<T> conversionparams_a, EntityTransformEvent.TransformReason transformReason, CreatureSpawnEvent.SpawnReason spawnReason) {
            // Paper start - entity zap event - allow cancellation of conversion post creation
        """);
        source.replace("before Mob/startRiding(Entity, boolean)/call level", "after Mob/startRiding(Entity, boolean)/call dropLeash", """
                    // Paper start - Expand EntityUnleashEvent
                    EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.UNKNOWN, true);
                    if (!event.callEvent()) { return flag1; }
                    this.dropLeash(true, event.isDropLeash());
                    // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("Mob/doHurtTarget(ServerLevel, Entity)/use Mth", """
                        entityliving.knockback((double) (f1 * 0.5F), (double) Mth.sin(this.getYRot() * 0.017453292F), (double) (-Mth.cos(this.getYRot() * 0.017453292F)), this, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.ENTITY_ATTACK); // CraftBukkit // Paper - knockback events
        """);
    }
}
