package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderman implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Random", """
        import com.destroystokyo.paper.event.entity.EndermanEscapeEvent; // Paper
        """);
        source.replace("head EntityEnderman/setGoalTarget(EntityLiving)", "after EntityEnderman/setGoalTarget(EntityLiving)/call setGoalTarget", """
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
        source.insert("before EntityEnderman/f(EntityHuman)", """
            // Paper start - OBFHELPER - ok not really, but verify this on updates
        """);
        source.insert("head EntityEnderman/f(EntityHuman)", """
                boolean shouldAttack = f_real(entityhuman);
                com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent event = new com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent((org.bukkit.entity.Enderman) getBukkitEntity(), (org.bukkit.entity.Player) entityhuman.getBukkitEntity());
                event.setCancelled(!shouldAttack);
                return event.callEvent();
            }
            private boolean f_real(EntityHuman entityhuman) {
                // Paper end
        """);
        source.replace("EntityEnderman/mobTick()/minus", """
                    if (f > 0.5F && this.world.e(new BlockPosition(this)) && this.random.nextFloat() * 30.0F < (f - 0.4F) * 2.0F && tryEscape(EndermanEscapeEvent.Reason.RUNAWAY)) { // Paper
        """);
        source.insert("before EntityEnderman/dz()", """
            public boolean teleportRandomly() { return dz(); } // Paper - OBFHELPER
        """);
        source.replace("before EntityEnderman/damageEntity(DamageSource, float)/instance_of", "before EntityEnderman/damageEntity(DamageSource, float)/i", """
                } else if (damagesource instanceof EntityDamageSourceIndirect && tryEscape(EndermanEscapeEvent.Reason.INDIRECT)) { // Paper
        """);
        source.replace("EntityEnderman/damageEntity(DamageSource, float)/not_equal_to", """
                    if (damagesource.ignoresArmor() && this.random.nextInt(10) != 0 && tryEscape(damagesource == DamageSource.DROWN ? EndermanEscapeEvent.Reason.DROWN : EndermanEscapeEvent.Reason.CRITICAL_HIT)) { // Paper
        """);
        source.replace("EntityEnderman/PathfinderGoalEndermanPickupBlock/e()/iblockdata", """
                    IBlockData iblockdata = world.getTypeIfLoaded(blockposition); // Paper
                    if (iblockdata == null) return; // Paper
        """);
        source.replace("after EntityEnderman/PathfinderGoalEndermanPickupBlock/e()/call a", "after EntityEnderman/PathfinderGoalEndermanPickupBlock/e()/call setAir", """
                        // CraftBukkit start - Pickup event
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.enderman, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                            //this.enderman.setCarried(iblockdata); // Paper - moved down
                            world.setAir(blockposition);
                            this.enderman.setCarried(Block.getValidBlockForPosition(iblockdata, this.enderman.world, blockposition)); // Paper - Fix MC-124320
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityEnderman/PathfinderGoalEndermanPlaceBlock/a", """
                private EntityEnderman getEnderman() { return this.a; } // Paper - OBFHELPER
        """);
        source.replace("EntityEnderman/PathfinderGoalEndermanPlaceBlock/e()/iblockdata", """
                    IBlockData iblockdata = world.getTypeIfLoaded(blockposition); // Paper
                    if (iblockdata == null) return; // Paper
        """);
        source.replace("after EntityEnderman/PathfinderGoalEndermanPlaceBlock/e()/call down", "after EntityEnderman/PathfinderGoalEndermanPlaceBlock/e()/iblockdata2", """
                    IBlockData iblockdata2 = Block.getValidBlockForPosition(getEnderman().getCarried(), getEnderman().world, blockposition); // Paper - Fix MC-124320
        """);
        source.insert("after EntityEnderman/PathfinderGoalEndermanPlaceBlock/e()/call a", """
                        // CraftBukkit start - Place event
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.a, blockposition, iblockdata2).isCancelled()) {
        """);
        source.insert("after EntityEnderman/PathfinderGoalEndermanPlaceBlock/e()/type_cast", """
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityEnderman/PathfinderGoalPlayerWhoLookedAtTarget/i", """
                private final EntityEnderman i; public EntityEnderman getEnderman() { return i; } // Paper - OBFHELPER
        """);
        source.replace("after EntityEnderman/PathfinderGoalPlayerWhoLookedAtTarget/e()/call f", "before EntityEnderman/PathfinderGoalPlayerWhoLookedAtTarget/e()/call dz", """
                                if (((EntityHuman) this.d).h(this.i) < 16.0D && this.getEnderman().tryEscape(EndermanEscapeEvent.Reason.STARE)) { // Paper
        """);
    }
}
