package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TargetGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TargetGoal/canContinueToUse()/call setTarget", """
                            this.mob.setTarget(target, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY, true); // CraftBukkit
        """);
        source.replace("head TargetGoal/stop()/block", "after TargetGoal/stop()/access mob", """
                this.mob.setTarget(null, org.bukkit.event.entity.EntityTargetEvent.TargetReason.FORGOT_TARGET, true); // CraftBukkit
        """);
    }
}
