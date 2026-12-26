package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Enderman implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Enderman/setTarget(LivingEntity)", """
            // Paper start - EndermanEscapeEvent
            private boolean tryEscape(com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason reason) {
                return new com.destroystokyo.paper.event.entity.EndermanEscapeEvent((org.bukkit.craftbukkit.entity.CraftEnderman) this.getBukkitEntity(), reason).callEvent();
            }
            // Paper end - EndermanEscapeEvent

        """);
        source.replace("before Enderman/setTarget(LivingEntity)/target", "after Enderman/setTarget(LivingEntity)/call setTarget", """
            // CraftBukkit start - fire event
            public boolean setTarget(@Nullable LivingEntity target, org.bukkit.event.entity.EntityTargetEvent.@Nullable TargetReason reason) {
                if (!super.setTarget(target, reason)) {
                    return false;
                }
                target = this.getTarget();
                // CraftBukkit end
        """);
        source.insert("tail Enderman/setTarget(LivingEntity)", "        return true; // CraftBukkit\n");
        source.insert("before Enderman/isBeingStaredBy(Player)/call test", """
                // Paper start - EndermanAttackPlayerEvent
                final boolean shouldAttack = this.isBeingStaredBy0(player);
                final com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent event = new com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent((org.bukkit.entity.Enderman) getBukkitEntity(), (org.bukkit.entity.Player) player.getBukkitEntity());
                event.setCancelled(!shouldAttack);
                return event.callEvent();
            }

            boolean isBeingStaredBy0(Player player) {
                // Paper end - EndermanAttackPlayerEvent
        """);
        source.replace("Enderman/customServerAiStep(ServerLevel)/call canSeeSky", """
                    if (br > 0.5F && level.canSeeSky(this.blockPosition()) && this.random.nextFloat() * 30.0F < (br - 0.4F) * 2.0F && this.tryEscape(com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason.RUNAWAY)) { // Paper - EndermanEscapeEvent
        """);
        source.replace("before Enderman/hurtServer(ServerLevel, DamageSource, float)/call is", "after Enderman/hurtServer(ServerLevel, DamageSource, float)/call repeatedlyTryToTeleport [1/2]", """
                if (source.is(DamageTypeTags.IS_PROJECTILE) && !this.isPassenger()) { // Paper - diff on change - below line relies on this matching projectiles
                    if (this.tryEscape(com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason.INDIRECT)) this.repeatedlyTryToTeleport(); // Paper - EndermanEscapeEvent
        """);
        source.replace("Enderman/hurtServer(ServerLevel, DamageSource, float)/call repeatedlyTryToTeleport [2/2]", """
                    if (this.tryEscape(com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason.INDIRECT)) this.repeatedlyTryToTeleport(); // Paper - EndermanEscapeEvent
        """);
        source.insert("before Enderman/hurtServer(ServerLevel, DamageSource, float)/call teleport", """
                    if (this.tryEscape(source.is(DamageTypeTags.IS_DROWNING) ? com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason.DROWN : com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason.CRITICAL_HIT)) { // Paper - EndermanEscapeEvent
        """);
        source.insert("after Enderman/hurtServer(ServerLevel, DamageSource, float)/call teleport", "            } // Paper - EndermanEscapeEvent\n");
        source.insert("before Enderman/requiresCustomPersistence()", """
            // Paper start
            public void setCreepy(boolean creepy) {
                this.entityData.set(DATA_CREEPY, creepy);
            }

            public void setHasBeenStaredAt(boolean hasBeenStaredAt) {
                this.entityData.set(DATA_STARED_AT, hasBeenStaredAt);
            }
            // Paper end

        """);
        source.replace("Enderman/EndermanLeaveBlockGoal/tick()/targetState", """
                    BlockState targetState = level.getBlockStateIfLoaded(pos); // Paper - Prevent endermen from loading chunks
                    if (targetState == null) return; // Paper - Prevent endermen from loading chunks
        """);
        source.insert("before Enderman/EndermanLeaveBlockGoal/tick()/call setBlockAndUpdate", """
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.enderman, pos, carried)) { // CraftBukkit - Place event
        """);
        source.insert("after Enderman/EndermanLeaveBlockGoal/tick()/call setCarriedBlock", "                    } // CraftBukkit\n");
        source.replace("Enderman/EndermanLookForPlayerGoal/tick()/less_than", """
                                if (this.target.distanceToSqr(this.enderman) < 16.0 && this.enderman.tryEscape(com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason.STARE)) { // Paper - EndermanEscapeEvent
        """);
        source.replace("Enderman/EndermanTakeBlockGoal/tick()/call getBlockState", """
                    BlockState blockState = level.getBlockStateIfLoaded(pos); // Paper - Prevent endermen from loading chunks
                    if (blockState == null) return; // Paper - Prevent endermen from loading chunks
        """);
        source.insert("before Enderman/EndermanTakeBlockGoal/tick()/call removeBlock", """
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.enderman, pos, blockState.getFluidState().createLegacyBlock())) { // Paper - Place event
        """);
        source.insert("after Enderman/EndermanTakeBlockGoal/tick()/call getBlock", "                } // CraftBukkit\n");
    }
}
