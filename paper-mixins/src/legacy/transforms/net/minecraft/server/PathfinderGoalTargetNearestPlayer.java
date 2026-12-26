package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalTargetNearestPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PathfinderGoalTargetNearestPlayer/c()", "before PathfinderGoalTargetNearestPlayer/c()/call c", """
                this.b.setGoalTarget(this.e, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER, true); // CraftBukkit - added reason
        """);
    }
}
