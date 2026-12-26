package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderMan implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnderMan/setTarget(LivingEntity, EntityTargetEvent.TargetReason, boolean)", """
            // Paper start - EndermanEscapeEvent
            private boolean tryEscape(com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason reason) {
                return new com.destroystokyo.paper.event.entity.EndermanEscapeEvent((org.bukkit.craftbukkit.entity.CraftEnderman) this.getBukkitEntity(), reason).callEvent();
            }
            // Paper end - EndermanEscapeEvent

        """);
        source.insert("head EnderMan/isBeingStaredBy(Player)", """
            // Paper start - EndermanAttackPlayerEvent
                boolean shouldAttack = isBeingStaredBy0(player);
                com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent event = new com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent((org.bukkit.entity.Enderman) getBukkitEntity(), (org.bukkit.entity.Player) player.getBukkitEntity());
                event.setCancelled(!shouldAttack);
                return event.callEvent();
            }
            private boolean isBeingStaredBy0(Player player) {
            // Paper end - EndermanAttackPlayerEvent
        """);
        source.replace("EnderMan/customServerAiStep(ServerLevel)/minus", """
                    if (f > 0.5F && world.canSeeSky(this.blockPosition()) && this.random.nextFloat() * 30.0F < (f - 0.4F) * 2.0F && this.tryEscape(com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason.RUNAWAY)) { // Paper - EndermanEscapeEvent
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
                this.entityData.set(EnderMan.DATA_CREEPY, creepy);
            }

            public void setHasBeenStaredAt(boolean hasBeenStaredAt) {
                this.entityData.set(EnderMan.DATA_STARED_AT, hasBeenStaredAt);
            }
            // Paper end

        """);
        source.replace("EnderMan/EndermanLeaveBlockGoal/tick()/iblockdata", """
                    BlockState iblockdata = world.getBlockStateIfLoaded(blockposition); // Paper - Prevent endermen from loading chunks
                    if (iblockdata == null) return; // Paper - Prevent endermen from loading chunks
        """);
        source.replace("EnderMan/EndermanTakeBlockGoal/tick()/iblockdata", """
                    BlockState iblockdata = world.getBlockStateIfLoaded(blockposition); // Paper - Prevent endermen from loading chunks
                    if (iblockdata == null) return; // Paper - Prevent endermen from loading chunks
        """);
        source.replace("EnderMan/EndermanTakeBlockGoal/tick()/access AIR", """
                        if (CraftEventFactory.callEntityChangeBlockEvent(this.enderman, blockposition, iblockdata.getFluidState().createLegacyBlock())) { // CraftBukkit - Place event // Paper - fix wrong block state
        """);
        source.replace("EnderMan/EndermanLookForPlayerGoal/tick()/less_than", """
                                if (this.target.distanceToSqr((Entity) this.enderman) < 16.0D && this.enderman.tryEscape(com.destroystokyo.paper.event.entity.EndermanEscapeEvent.Reason.STARE)) { // Paper - EndermanEscapeEvent
        """);
    }
}
