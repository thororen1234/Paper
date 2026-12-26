package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalHurtByTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PathfinderGoalHurtByTarget/c()/modifiers", "after PathfinderGoalHurtByTarget/c()/call setGoalTarget", """
                this.e.setGoalTarget(this.e.getLastDamager(), org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_ENTITY, true); // CraftBukkit - reason
        """);
        source.replace("head PathfinderGoalHurtByTarget/a(EntityInsentient, EntityLiving)", "tail PathfinderGoalHurtByTarget/a(EntityInsentient, EntityLiving)", """
                entityinsentient.setGoalTarget(entityliving, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_NEARBY_ENTITY, true); // CraftBukkit - reason
        """);
    }
}
