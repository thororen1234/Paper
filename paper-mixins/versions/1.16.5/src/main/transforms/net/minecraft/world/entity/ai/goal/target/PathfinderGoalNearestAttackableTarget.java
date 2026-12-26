package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalNearestAttackableTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail PathfinderGoalNearestAttackableTarget/<init>(EntityInsentient, Class<T>, int, boolean, boolean, Predicate<EntityLiving>)", """
                if (entityinsentient.world.paperConfig.entitiesTargetWithFollowRange) this.d.useFollowRange(); // Paper
        """);
        source.replace("head PathfinderGoalNearestAttackableTarget/c()/block", "before PathfinderGoalNearestAttackableTarget/c()/call c", """
                this.e.setGoalTarget(this.c, c instanceof EntityPlayer ? org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER : org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY, true); // CraftBukkit - reason
        """);
    }
}
