package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityWolf implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use com", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTargetEvent.TargetReason;
        // CraftBukkit end
        """);
        source.insert("before EntityWolf/E()", """
            // CraftBukkit - add overriden version
            @Override
            public void setGoalTarget(EntityLiving entityliving, org.bukkit.event.entity.EntityTargetEvent.TargetReason reason, boolean fire) {
                super.setGoalTarget(entityliving, reason, fire);
                if (entityliving == null) {
                    this.setAngry(false);
                } else if (!this.isTamed()) {
                    this.setAngry(true);
                }
            }
            // CraftBukkit end

        """);
        source.replace("head EntityWolf/z()", "tail EntityWolf/z()", """
                // CraftBukkit - (getFloat(18) < 10) -> (getFloat(18) < this.getMaxHealth() / 2)
                return this.isAngry() ? "mob.wolf.growl" : (this.random.nextInt(3) == 0 ? (this.isTamed() && this.datawatcher.getFloat(18) < this.getMaxHealth() / 2 ? "mob.wolf.whine" : "mob.wolf.panting") : "mob.wolf.bark");
        """);
        source.replace("before EntityWolf/damageEntity(DamageSource, float)/call setSitting", "before EntityWolf/damageEntity(DamageSource, float)/instance_of", """
                    // CraftBukkit - moved into EntityLiving.d(DamageSource, float)
                    // this.bm.setSitting(false);
        """);
        source.replace("EntityWolf/a(EntityHuman)/call heal", """
                                this.heal((float) itemfood.getNutrition(itemstack), org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // CraftBukkit
        """);
        source.replace("after EntityWolf/a(EntityHuman)/call n [1/2]", "tail EntityWolf/a(EntityHuman)/block [11/17]", """
                        this.setGoalTarget((EntityLiving) null, TargetReason.FORGOT_TARGET, true); // CraftBukkit - reason
        """);
        source.replace("EntityWolf/a(EntityHuman)/call nextInt", """
                        // CraftBukkit - added event call and isCancelled check.
                        if (this.random.nextInt(3) == 0 && !CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) {
        """);
        source.replace("after EntityWolf/a(EntityHuman)/call n [2/2]", "after EntityWolf/a(EntityHuman)/type_cast [8/10]", """
                            this.setGoalTarget((EntityLiving) null, TargetReason.FORGOT_TARGET, true);
        """);
        source.replace("EntityWolf/a(EntityHuman)/call setHealth", """
                            this.setHealth(this.getMaxHealth()); // CraftBukkit - 20.0 -> getMaxHealth()
        """);
        source.replace("head EntityWolf/isTypeNotPersistent()", "tail EntityWolf/isTypeNotPersistent()", """
                return !this.isTamed() /*&& this.ticksLived > 2400*/; // CraftBukkit
        """);
    }
}
