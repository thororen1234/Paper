package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityWolf implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTargetEvent.TargetReason;
        // CraftBukkit end
        """);
        source.insert("after EntityWolf/initAttributes()", """

            // CraftBukkit - add overriden version
            @Override
            public boolean setGoalTarget(EntityLiving entityliving, org.bukkit.event.entity.EntityTargetEvent.TargetReason reason, boolean fire) {
                if (!super.setGoalTarget(entityliving, reason, fire)) {
                    return false;
                }
                entityliving = getGoalTarget();
                if (entityliving == null) {
                    this.setAngry(false);
                } else if (!this.isTamed()) {
                    this.setAngry(true);
                }
                return true;
            }
            // CraftBukkit end
        """);
        source.replace("EntityWolf/damageEntity(DamageSource, float)/call setSitting", """
                        // CraftBukkit - moved into EntityLiving.d(DamageSource, float)
                        // this.goalSit.setSitting(false);
        """);
        //? if < 1.13.2 {
        /*source.replace("after EntityWolf/damageEntity(DamageSource, float)/if [2/3]", "before EntityWolf/damageEntity(DamageSource, float)/instance_of", "");
        *///?}
        source.replace("EntityWolf/a(EntityHuman, EnumHand)/call heal", """
                                this.heal((float) itemfood.getNutrition(itemstack), org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // CraftBukkit
        """);
        source.replace(
            //? if >= 1.13.2 {
            "after EntityWolf/a(EntityHuman, EnumHand)/call q [1/2]", "tail EntityWolf/a(EntityHuman, EnumHand)/block [10/15]",
            //?} else {
            /*"after EntityWolf/a(EntityHuman, EnumHand)/call p [1/4]", "tail EntityWolf/a(EntityHuman, EnumHand)/block [10/15]",
            *///?}
            """
                        this.setGoalTarget((EntityLiving) null, TargetReason.FORGOT_TARGET, true); // CraftBukkit - reason
        """);
        source.replace("before EntityWolf/a(EntityHuman, EnumHand)/call nextInt", "before EntityWolf/a(EntityHuman, EnumHand)/call c", """
                        // CraftBukkit - added event call and isCancelled check.
                        if (this.random.nextInt(3) == 0 && !CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) {
        """);
        source.replace("EntityWolf/a(EntityHuman, EnumHand)/call setHealth", """
                            this.setHealth(this.getMaxHealth()); // CraftBukkit - 20.0 -> getMaxHealth()
        """);
        //? if >= 1.13.2 {
        source.replace("head EntityWolf/createChild(EntityAgeable)", "before EntityWolf/createChild(EntityAgeable)/uuid", """
                EntityWolf entitywolf = EntityTypes.WOLF.create(world); // Paper
        """);
        //?}
    }
}
