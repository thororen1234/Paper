package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityBee implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityBee/ticksSincePollination", "after EntityBee/cannotEnterHiveTicks", """
            public int cannotEnterHiveTicks; // PAIL private -> public
        """);
        source.replace("after EntityBee/<init>(EntityTypes<? extends EntityBee>, World)/call super", "after EntityBee/<init>(EntityTypes<? extends EntityBee>, World)/int_literal", """
                // Paper start - apply gravity to bees when they get stuck in the void, fixes MC-167279
                this.moveController = new ControllerMoveFlying(this, 20, true) {
                    @Override
                    public void tick() {
                        if (getEntity().locY() <= 0) {
                            getEntity().setNoGravity(false);
                        }
                        super.tick();
                    }
                };
                // Paper end
        """);
        source.replace("EntityBee/B(Entity)/multiply", """
                            ((EntityLiving) entity).addEffect(new MobEffect(MobEffects.POISON, b0 * 20, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("EntityBee/B(Entity)/null_literal", """
                    this.setGoalTarget((EntityLiving) null, org.bukkit.event.entity.EntityTargetEvent.TargetReason.FORGOT_TARGET, true); // CraftBukkit
        """);
        source.insert("before EntityBee/eK()/tileentity", """
                    if (!this.world.isLoadedAndInBounds(hivePos)) return false; // Paper
        """);
        source.insert("head EntityBee/i(BlockPosition)", """
                if (!this.world.isLoadedAndInBounds(blockposition)) return false; // Paper
        """);
        source.insert("before EntityBee/eP()/tileentity", """
                    if (world.getChunkIfLoadedImmediately(hivePos.getX() >> 4, hivePos.getZ() >> 4) == null) return true; // Paper - just assume the hive is still there, no need to load the chunk(s)
        """);
        source.replace("before EntityBee/damageEntity(DamageSource, float)/type_cast", "before EntityBee/damageEntity(DamageSource, float)/call l", """
                    // CraftBukkit start
                    boolean result = super.damageEntity(damagesource, f);

                    if (result && !this.world.isClientSide && entity instanceof EntityHuman && !((EntityHuman) entity).isCreative() && this.hasLineOfSight(entity) && !this.isNoAI()) {
        """);
        source.replace("EntityBee/damageEntity(DamageSource, float)/call damageEntity", """
                    return result;
                    // CraftBukkit end
        """);
        source.replace("head EntityBee/d/<init>()", "tail EntityBee/d/<init>()", """
                    super(); // CraftBukkit - decompile error
        """);
        source.insert("after EntityBee/d/g()/call a", """
                        if (!EntityBee.this.world.isLoadedAndInBounds(EntityBee.this.hivePos)) return false; // Paper
        """);
        source.insert("after EntityBee/d/c()/modifiers", """
                    if (!EntityBee.this.world.isLoadedAndInBounds(EntityBee.this.hivePos)) return; // Paper
        """);
        source.replace("head EntityBee/g/<init>()", "tail EntityBee/g/<init>()", """
                    super(); // CraftBukkit - decompile error
        """);
        source.replace("before EntityBee/g/e()/if [9/9]", "before EntityBee/g/e()/call triggerEffect", """
                                if (flag && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(EntityBee.this, blockposition, iblockdata.set(blockstateinteger, (Integer) iblockdata.get(blockstateinteger) + 1)).isCancelled()) { // Spigot
        """);
        source.replace("head EntityBee/i/<init>()", "tail EntityBee/i/<init>()", """
                    super(); // CraftBukkit - decompile error
        """);
        source.replace("head EntityBee/k/<init>()", "before EntityBee/k/<init>()/call a", """
                    super(); // CraftBukkit - decompile error
        """);
        source.replace("head EntityBee/f/<init>()", "after EntityBee/f/<init>()/call super", """
                    super(); // CraftBukkit - decompile error
        """);
        source.replace("head EntityBee/e/<init>()", "after EntityBee/e/<init>()/call super", """
                    super(); // CraftBukkit - decompile error
        """);
        source.replace("after EntityBee/h/a(EntityInsentient, EntityLiving)/call a", "after EntityBee/h/a(EntityInsentient, EntityLiving)/call setGoalTarget", """
                        entityinsentient.setGoalTarget(entityliving, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_ENTITY, true); // CraftBukkit - reason
        """);
    }
}
