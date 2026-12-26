package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bee implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Bee/underWaterTicks", """
            public net.kyori.adventure.util.TriState rollingOverride = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Rolling override
        """);
        source.replace("Bee/<init>(EntityType<? extends Bee>, Level)/int_literal", """
                // Paper start - Fix MC-167279
                class BeeFlyingMoveControl extends FlyingMoveControl {
                    public BeeFlyingMoveControl(final Mob entity, final int maxPitchChange, final boolean noGravity) {
                        super(entity, maxPitchChange, noGravity);
                    }

                    @Override
                    public void tick() {
                        if (this.mob.getY() <= Bee.this.level().getMinY()) {
                            this.mob.setNoGravity(false);
                        }
                        super.tick();
                    }
                }
                this.moveControl = new BeeFlyingMoveControl(this, 20, true);
                // Paper end - Fix MC-167279
        """);
        source.insert("before Bee/addAdditionalSaveData(CompoundTag)/use super", """
                // CraftBukkit start - selectively save data
                this.addAdditionalSaveData(compound, true);
            }

            @Override
            public void addAdditionalSaveData(CompoundTag compound, boolean includeAll) {
                // CraftBukkit end
        """);
        source.replace("Bee/addAdditionalSaveData(CompoundTag)/call hasHive", """
                if (includeAll && this.hasHive()) { // CraftBukkit - selectively save hive
        """);
        source.replace("Bee/addAdditionalSaveData(CompoundTag)/call hasSavedFlowerPos", """
                if (includeAll && this.hasSavedFlowerPos()) { // CraftBukkit - selectively save hive
        """);
        source.replace("Bee/doHurtTarget(ServerLevel, Entity)/multiply", """
                            livingEntity.addEffect(new MobEffectInstance(MobEffects.POISON, i * 20, 0), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("Bee/getBeehiveBlockEntity()/call level", """
                    // Paper start - move over logic to accommodate isTooFarAway with chunk load check
                    return this.isTooFarAway(this.hivePos) || this.level().getChunkIfLoadedImmediately(this.hivePos.getX() >> 4, this.hivePos.getZ() >> 4) == null
                        ? null
                        : this.level().getBlockEntity(this.hivePos, BlockEntityType.BEEHIVE).orElse(null);
                    // Paper end
        """);
        source.insert("head Bee/setRolling(boolean)", """
                isRolling = this.rollingOverride.toBooleanOrElse(isRolling); // Paper - Rolling override
        """);
        source.replace("Bee/mobInteract(Player, InteractionHand)/call addEffect", """
                            this.addEffect(beeInteractionEffect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD); // Paper - Add missing effect cause
        """);
        source.insert("before Bee/hurtServer(ServerLevel, DamageSource, float)/call stopPollinating", """
                    if (!super.hurtServer(level, damageSource, amount)) return false; // CraftBukkit - Only stop pollinating if entity was damaged
        """);
        source.replace("Bee/hurtServer(ServerLevel, DamageSource, float)/use super", """
                    return true; // CraftBukkit - Only stop pollinating if entity was damaged
        """);
        source.replace("Bee/BeeGoToHiveGoal/call level", """
                int travellingTicks = Bee.this.random.nextInt(10); // CraftBukkit - SPIGOT-7495: Give Bees another chance and let them use their own random, avoid concurrency issues
        """);
        source.replace("Bee/BeeGoToKnownFlowerGoal/call level", """
                int travellingTicks = Bee.this.random.nextInt(10); // CraftBukkit - SPIGOT-7495: Give Bees another chance and let them use their own random, avoid concurrency issues
        """);
        source.replace("Bee/BeeGrowCropGoal/tick()/not_equal_to", """
                                if (blockState1 != null && org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(Bee.this, blockPos, blockState1)) { // CraftBukkit
        """);
        source.replace("Bee/BeeHurtByOtherGoal/alertOther(Mob, LivingEntity)/call setTarget", """
                        mob.setTarget(target, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_ENTITY, true); // CraftBukkit - reason
        """);
        source.replace("after Bee/BeePollinateGoal/tick()/access remainingCooldownBeforeLocatingNewFlower", "before Bee/BeePollinateGoal/tick()/vec3", """
                        } else if (Bee.this.savedFlowerPos != null) { // Paper - add null check since API can manipulate this
        """);
    }
}
