package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityWolf implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityWolf", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTargetEvent.TargetReason;
        // CraftBukkit end

        """);
        source.replace("EntityWolf/initPathfinder()/new_array", """
                this.targetSelector.a(3, (new PathfinderGoalHurtByTarget(this, new Class[0])).a(new Class[0])); // CraftBukkit - decompile error
        """);
        source.insert("after EntityWolf/eU()", """

            // CraftBukkit - add overriden version
            @Override
            public boolean setGoalTarget(EntityLiving entityliving, org.bukkit.event.entity.EntityTargetEvent.TargetReason reason, boolean fire) {
                if (!super.setGoalTarget(entityliving, reason, fire)) {
                    return false;
                }
                entityliving = getGoalTarget();
                /* // PAIL
                if (entityliving == null) {
                    this.setAngry(false);
                } else if (!this.isTamed()) {
                    this.setAngry(true);
                }
                */
                return true;
            }
            // CraftBukkit end
        """);
        source.replace("before EntityWolf/damageEntity(DamageSource, float)/call setWillSit", "before EntityWolf/damageEntity(DamageSource, float)/instance_of", """
                    // this.setWillSit(false); // CraftBukkit - moved into EntityLiving.damageEntity(DamageSource, float)
        """);
        source.replace("EntityWolf/setTamed(boolean)/float_literal", """
                    this.setHealth(this.getMaxHealth()); // CraftBukkit - 20.0 -> getMaxHealth()
        """);
        source.replace("EntityWolf/b(EntityHuman, EnumHand)/call heal", """
                            this.heal((float) item.getFoodInfo().getNutrition(), org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // CraftBukkit
        """);
        source.replace("after EntityWolf/b(EntityHuman, EnumHand)/call o [1/2]", "before EntityWolf/b(EntityHuman, EnumHand)/return [3/7]", """
                                this.setGoalTarget((EntityLiving) null, TargetReason.FORGOT_TARGET, true); // CraftBukkit - reason
        """);
        source.replace("before EntityWolf/b(EntityHuman, EnumHand)/call nextInt", "before EntityWolf/b(EntityHuman, EnumHand)/call tame", """
                        // CraftBukkit - added event call and isCancelled check.
                        if (this.random.nextInt(3) == 0 && !CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) {
        """);
    }
}
