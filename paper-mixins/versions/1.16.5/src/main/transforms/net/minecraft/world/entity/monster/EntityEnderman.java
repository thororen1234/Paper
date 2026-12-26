package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderman implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Random", """
        import com.destroystokyo.paper.event.entity.EndermanEscapeEvent; // Paper
        """);
        source.replace("after EntityEnderman/setGoalTarget(EntityLiving)/modifiers", "after EntityEnderman/setGoalTarget(EntityLiving)/call setGoalTarget", """
                // CraftBukkit start - fire event
                setGoalTarget(entityliving, org.bukkit.event.entity.EntityTargetEvent.TargetReason.UNKNOWN, true);
            }

            // Paper start
            private boolean tryEscape(EndermanEscapeEvent.Reason reason) {
                return new EndermanEscapeEvent((org.bukkit.craftbukkit.entity.CraftEnderman) this.getBukkitEntity(), reason).callEvent();
            }
            // Paper end

            @Override
            public boolean setGoalTarget(EntityLiving entityliving, org.bukkit.event.entity.EntityTargetEvent.TargetReason reason, boolean fireEvent) {
                if (!super.setGoalTarget(entityliving, reason, fireEvent)) {
                    return false;
                }
                entityliving = getGoalTarget();
                // CraftBukkit end
        """);
        source.insert("after EntityEnderman/setGoalTarget(EntityLiving)/if [1/2]", """
                return true;
        """);
        source.insert("before EntityEnderman/g(EntityHuman)", """
            // Paper start - OBFHELPER - ok not really, but verify this on updates
        """);
        source.insert("head EntityEnderman/g(EntityHuman)", """
                boolean shouldAttack = g_real(entityhuman);
                com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent event = new com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent((org.bukkit.entity.Enderman) getBukkitEntity(), (org.bukkit.entity.Player) entityhuman.getBukkitEntity());
                event.setCancelled(!shouldAttack);
                return event.callEvent();
            }
            private boolean g_real(EntityHuman entityhuman) {
                // Paper end
        """);
        source.replace("EntityEnderman/mobTick()/minus", """
                    if (f > 0.5F && this.world.e(this.getChunkCoordinates()) && this.random.nextFloat() * 30.0F < (f - 0.4F) * 2.0F && this.tryEscape(EndermanEscapeEvent.Reason.RUNAWAY)) { // Paper
        """);
        source.insert("before EntityEnderman/eL()", """
            public final boolean teleportRandomly() { return this.eL(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityEnderman/damageEntity(DamageSource, float)/i", """
                    if (this.tryEscape(EndermanEscapeEvent.Reason.INDIRECT)) { // Paper start
        """);
        source.insert("after EntityEnderman/damageEntity(DamageSource, float)/for_loop", """
                    } // Paper end
        """);
        source.replace("EntityEnderman/damageEntity(DamageSource, float)/call s_", """
                    if (!this.world.s_() && !(damagesource.getEntity() instanceof EntityLiving) && this.random.nextInt(10) != 0 && this.tryEscape(damagesource == DamageSource.DROWN ? EndermanEscapeEvent.Reason.DROWN : EndermanEscapeEvent.Reason.INDIRECT)) { // Paper - use to be critical hits as else, but mojang removed critical hits in 1.16.2 due to MC-185684
        """);
        source.replace("EntityEnderman/PathfinderGoalEndermanPickupBlock/e()/iblockdata", """
                    IBlockData iblockdata = world.getTypeIfLoaded(blockposition); // Paper
                    if (iblockdata == null) return; // Paper
        """);
        source.replace("after EntityEnderman/PathfinderGoalEndermanPickupBlock/e()/parenthesized", "after EntityEnderman/PathfinderGoalEndermanPickupBlock/e()/call setCarried", """
                        // CraftBukkit start - Pickup event
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.enderman, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                            world.a(blockposition, false);
                            this.enderman.setCarried(iblockdata.getBlock().getBlockData());
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityEnderman/PathfinderGoalEndermanPlaceBlock/e()/iblockdata", """
                    IBlockData iblockdata = world.getTypeIfLoaded(blockposition); // Paper
                    if (iblockdata == null) return; // Paper
        """);
        source.insert("after EntityEnderman/PathfinderGoalEndermanPlaceBlock/e()/call a", """
                            // CraftBukkit start - Place event
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.a, blockposition, iblockdata2).isCancelled()) {
        """);
        source.insert("after EntityEnderman/PathfinderGoalEndermanPlaceBlock/e()/call setCarried", """
                            }
                            // CraftBukkit end
        """);
        source.replace("EntityEnderman/PathfinderGoalPlayerWhoLookedAtTarget/i", """
                private final EntityEnderman i; public final EntityEnderman getEnderman() { return this.i; } // Paper - OBFHELPER
        """);
        source.replace("after EntityEnderman/PathfinderGoalPlayerWhoLookedAtTarget/e()/call g", "before EntityEnderman/PathfinderGoalPlayerWhoLookedAtTarget/e()/call eL", """
                                if (this.c.h((Entity) this.i) < 16.0D && this.getEnderman().tryEscape(EndermanEscapeEvent.Reason.STARE)) { // Paper
        """);
    }
}
