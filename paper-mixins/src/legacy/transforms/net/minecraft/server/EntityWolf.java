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
                        // PAIL : checkme
                        // this.goalSit.setSitting(false);
        """);
        source.replace("after EntityWolf/damageEntity(DamageSource, float)/if [2/3]", "before EntityWolf/damageEntity(DamageSource, float)/instance_of", "");
        source.replace(
            //? if >= 1.11.2 {
            "EntityWolf/a(EntityHuman, EnumHand)/call heal",
            //?} else {
            /*"EntityWolf/a(EntityHuman, EnumHand, ItemStack)/call heal",
            *///?}
            """
                                this.heal((float) itemfood.getNutrition(itemstack), org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // CraftBukkit
        """);
        source.replace(
            //? if >= 1.11.2 {
            "after EntityWolf/a(EntityHuman, EnumHand)/call o [1/2]", "tail EntityWolf/a(EntityHuman, EnumHand)/block [10/15]",
            //?} else {
            /*"after EntityWolf/a(EntityHuman, EnumHand, ItemStack)/call o [1/2]", "tail EntityWolf/a(EntityHuman, EnumHand, ItemStack)/block [10/15]",
            *///?}
            """
                        this.setGoalTarget((EntityLiving) null, TargetReason.FORGOT_TARGET, true); // CraftBukkit - reason
        """);
        source.replace(
            //? if >= 1.11.2 {
            "EntityWolf/a(EntityHuman, EnumHand)/call nextInt",
            //?} else {
            /*"EntityWolf/a(EntityHuman, EnumHand, ItemStack)/call nextInt",
            *///?}
            """
                        // CraftBukkit - added event call and isCancelled check.
                        if (this.random.nextInt(3) == 0 && !CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) {
        """);
        source.insert(
            //? if >= 1.11.2 {
            "after EntityWolf/a(EntityHuman, EnumHand)/call setHealth",
            //?} else {
            /*"after EntityWolf/a(EntityHuman, EnumHand, ItemStack)/call setHealth",
            *///?}
            """
                            this.setHealth(this.getMaxHealth()); // CraftBukkit - 20.0 -> getMaxHealth()
        """);
    }
}
