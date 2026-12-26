package io.papermc.paper.transforms.net.minecraft.world.entity.animal.bee;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bee implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Bee/underWaterTicks", """
            public net.kyori.adventure.util.TriState rollingOverride = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Rolling override
        """);
        source.replace("Bee/<init>(EntityType<? extends Bee>, Level)/new FlyingMoveControl<>", """
                // Paper start - Fix MC-167279
                class BeeFlyingMoveControl extends FlyingMoveControl<Mob> {
                    public BeeFlyingMoveControl(final Mob mob, final int maxTurn, final boolean hoversInPlace) {
                        super(mob, maxTurn, hoversInPlace);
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
        source.insert("before Bee/addAdditionalSaveData(ValueOutput)/call addAdditionalSaveData", """
                // CraftBukkit start - selectively save data
                this.addAdditionalSaveData(output, true);
            }

            @Override
            public void addAdditionalSaveData(final ValueOutput output, final boolean saveAll) {
                // CraftBukkit end
        """);
        source.insert("before Bee/addAdditionalSaveData(ValueOutput)/access hivePos", "        if (saveAll) { // Paper\n");
        source.insert("before Bee/addAdditionalSaveData(ValueOutput)/call hasNectar", "        } // Paper\n");
        source.replace("Bee/doHurtTarget(ServerLevel, Entity)/call addEffect", """
                            livingTarget.addEffect(new MobEffectInstance(MobEffects.POISON, poisonTime * 20, 0), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("Bee/getBeehiveBlockEntity()/call level", """
                    // Paper start - move over logic to accommodate isTooFarAway with chunk load check
                    return this.isTooFarAway(this.hivePos) || this.level().getChunkIfLoadedImmediately(this.hivePos.getX() >> 4, this.hivePos.getZ() >> 4) == null
                        ? null
                        : this.level().getBlockEntity(this.hivePos, BlockEntityTypes.BEEHIVE).orElse(null);
                    // Paper end
        """);
        source.replace("Bee/setRolling(boolean)/rolling", """
            public void setRolling(boolean rolling) { // Paper - Rolling override
                rolling = this.rollingOverride.toBooleanOrElse(rolling); // Paper - Rolling override
        """);
        source.replace("Bee/mobInteract(Player, InteractionHand)/call addEffect", """
                            this.addEffect(effect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD); // Paper - Add missing effect cause
        """);
        source.insert("before Bee/hurtServer(ServerLevel, DamageSource, float)/call stopPollinating", """
                if (!super.hurtServer(level, source, damage)) return false; // CraftBukkit - Only stop pollinating if entity was damaged
        """);
        source.replace("Bee/hurtServer(ServerLevel, DamageSource, float)/call hurtServer", """
                return true; // CraftBukkit - Only stop pollinating if entity was damaged
        """);
        source.replace("Bee/BeeGrowCropGoal/tick()/not_equal_to", """
                                if (growState != null && org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(Bee.this, belowPos, growState)) { // CraftBukkit
        """);
        source.replace("Bee/BeeHurtByOtherGoal/alertOther(Mob, LivingEntity)/call setTarget", """
                        other.setTarget(hurtByMob, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_NEARBY_ENTITY); // CraftBukkit - reason
        """);
        source.replace("after Bee/BeePollinateGoal/tick()/access remainingCooldownBeforeLocatingNewFlower", "before Bee/BeePollinateGoal/tick()/call add", """
                        } else if (Bee.this.savedFlowerPos != null) { // Paper - add null check since API can manipulate this
        """);
    }
}
