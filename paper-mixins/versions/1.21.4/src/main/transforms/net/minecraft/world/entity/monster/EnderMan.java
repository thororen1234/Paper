package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderMan implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EnderMan/setTarget(LivingEntity)/use super", """
                // CraftBukkit start - fire event
                this.setTarget(livingEntity, org.bukkit.event.entity.EntityTargetEvent.TargetReason.UNKNOWN, true);
            }

            // Paper start - EndermanEscapeEvent
            private boolean tryEscape(com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason reason) {
                return new com.destroystokyo.paper.event.entity.EndermanEscapeEvent((org.bukkit.craftbukkit.entity.CraftEnderman) this.getBukkitEntity(), reason).callEvent();
            }
            // Paper end - EndermanEscapeEvent

            @Override
            public boolean setTarget(LivingEntity livingEntity, org.bukkit.event.entity.EntityTargetEvent.TargetReason reason, boolean fireEvent) {
                if (!super.setTarget(livingEntity, reason, fireEvent)) {
                    return false;
                }
                livingEntity = this.getTarget();
                // CraftBukkit end
        """);
        source.insert("tail EnderMan/setTarget(LivingEntity)", """
                return true; // CraftBukkit
        """);
        source.insert("head EnderMan/isBeingStaredBy(Player)", """
                // Paper start - EndermanAttackPlayerEvent
                final boolean shouldAttack = isBeingStaredBy0(player);
                final com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent event = new com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent((org.bukkit.entity.Enderman) getBukkitEntity(), (org.bukkit.entity.Player) player.getBukkitEntity());
                event.setCancelled(!shouldAttack);
                return event.callEvent();
            }
            private boolean isBeingStaredBy0(Player player) {
                // Paper end - EndermanAttackPlayerEvent
        """);
        source.replace("EnderMan/customServerAiStep(ServerLevel)/minus", """
                        && this.random.nextFloat() * 30.0F < (lightLevelDependentMagicValue - 0.4F) * 2.0F && this.tryEscape(com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason.RUNAWAY)) { // Paper - EndermanEscapeEvent
        """);
        source.insert("before EnderMan/hurtServer(ServerLevel, DamageSource, float)/i", """
                        if (this.tryEscape(com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason.INDIRECT)) { // Paper - EndermanEscapeEvent
        """);
        source.insert("after EnderMan/hurtServer(ServerLevel, DamageSource, float)/for_loop", """
                        } // Paper - EndermanEscapeEvent
        """);
        source.insert("before EnderMan/requiresCustomPersistence()", """
            // Paper start
            public void setCreepy(boolean creepy) {
                this.entityData.set(DATA_CREEPY, creepy);
            }

            public void setHasBeenStaredAt(boolean hasBeenStaredAt) {
                this.entityData.set(DATA_STARED_AT, hasBeenStaredAt);
            }
            // Paper end

        """);
        source.replace("EnderMan/EndermanLeaveBlockGoal/tick()/blockState", """
                    BlockState blockState = level.getBlockStateIfLoaded(blockPos); // Paper - Prevent endermen from loading chunks
                    if (blockState == null) return; // Paper - Prevent endermen from loading chunks
        """);
        source.insert("before EnderMan/EndermanLeaveBlockGoal/tick()/int_literal", """
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.enderman, blockPos, carriedBlock)) { // CraftBukkit - Place event
        """);
        source.insert("after EnderMan/EndermanLeaveBlockGoal/tick()/call setCarriedBlock", """
                            } // CraftBukkit
        """);
        source.replace("EnderMan/EndermanLookForPlayerGoal/tick()/less_than", """
                                if (this.target.distanceToSqr(this.enderman) < 16.0 && this.enderman.tryEscape(com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason.STARE)) { // Paper - EndermanEscapeEvent
        """);
        source.replace("EnderMan/EndermanTakeBlockGoal/tick()/blockState", """
                    BlockState blockState = level.getBlockStateIfLoaded(blockPos); // Paper - Prevent endermen from loading chunks
                    if (blockState == null) return; // Paper - Prevent endermen from loading chunks
        """);
        source.insert("before EnderMan/EndermanTakeBlockGoal/tick()/boolean_literal", """
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.enderman, blockPos, blockState.getFluidState().createLegacyBlock())) { // CraftBukkit - Place event // Paper - fix wrong block state
        """);
        source.insert("after EnderMan/EndermanTakeBlockGoal/tick()/call getBlock", """
                        } // CraftBukkit
        """);
    }
}
