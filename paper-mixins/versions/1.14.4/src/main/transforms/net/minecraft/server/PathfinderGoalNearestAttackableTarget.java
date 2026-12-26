package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalNearestAttackableTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PathfinderGoalNearestAttackableTarget/c()/block", "before PathfinderGoalNearestAttackableTarget/c()/call c", """
                this.e.setGoalTarget(this.c, c instanceof EntityPlayer ? org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER : org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY, true); // Craftbukkit - reason
        """);
    }
}
