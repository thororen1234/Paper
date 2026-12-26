package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalHurtByTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.9.4 {
            "head PathfinderGoalHurtByTarget/c()", "after PathfinderGoalHurtByTarget/c()/call setGoalTarget",
            //?} else {
            /*"head PathfinderGoalHurtByTarget/c()", "before PathfinderGoalHurtByTarget/c()/call be",
            *///?}
            """
                this.e.setGoalTarget(this.e.getLastDamager(), org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_ENTITY, true); // CraftBukkit - reason
        """);
        source.replace("head PathfinderGoalHurtByTarget/a(EntityCreature, EntityLiving)", "tail PathfinderGoalHurtByTarget/a(EntityCreature, EntityLiving)", """
                entitycreature.setGoalTarget(entityliving, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_NEARBY_ENTITY, true); // CraftBukkit - reason
        """);
    }
}
