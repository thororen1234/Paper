package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalNearestAttackableTargetInsentient implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PathfinderGoalNearestAttackableTargetInsentient/c()", "before PathfinderGoalNearestAttackableTargetInsentient/c()/call c", """
                this.b.setGoalTarget(this.e, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY, true); // CraftBukkit - reason
        """);
    }
}
