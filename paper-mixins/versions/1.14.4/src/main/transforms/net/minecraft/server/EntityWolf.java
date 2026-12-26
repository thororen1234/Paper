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
        source.replace("EntityWolf/initPathfinder()/new_array", """
                this.targetSelector.a(3, (new PathfinderGoalHurtByTarget(this, new Class[0])).a(new Class[0])); // CraftBukkit - decompile error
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
        source.insert("before EntityWolf/a(NBTTagCompound)/if", """
                // CraftBukkit start - moved from below, SPIGOT-4893
                if (this.getGoalTarget() == null && this.isAngry()) {
                    this.setAngry(false);
                }
                // CraftBukkit end
        """);
        source.replace("EntityWolf/movementTick()/equal_to", """
                if (false && !this.world.isClientSide && this.getGoalTarget() == null && this.isAngry()) { // CraftBukkit - SPIGOT-4893
        """);
        source.replace("EntityWolf/damageEntity(DamageSource, float)/call setSitting", """
                        // CraftBukkit - moved into EntityLiving.d(DamageSource, float)
                        // this.goalSit.setSitting(false);
        """);
        source.replace("EntityWolf/a(EntityHuman, EnumHand)/call heal", """
                                this.heal((float) item.getFoodInfo().getNutrition(), org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // CraftBukkit
        """);
        source.replace("after EntityWolf/a(EntityHuman, EnumHand)/call o [1/2]", "tail EntityWolf/a(EntityHuman, EnumHand)/block [10/15]", """
                        this.setGoalTarget((EntityLiving) null, TargetReason.FORGOT_TARGET, true); // CraftBukkit - reason
        """);
        source.replace("before EntityWolf/a(EntityHuman, EnumHand)/call nextInt", "before EntityWolf/a(EntityHuman, EnumHand)/call tame", """
                        // CraftBukkit - added event call and isCancelled check.
                        if (this.random.nextInt(3) == 0 && !CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) {
        """);
        source.replace("EntityWolf/a(EntityHuman, EnumHand)/call setHealth", """
                            this.setHealth(this.getMaxHealth()); // CraftBukkit - 20.0 -> getMaxHealth()
        """);
    }
}
