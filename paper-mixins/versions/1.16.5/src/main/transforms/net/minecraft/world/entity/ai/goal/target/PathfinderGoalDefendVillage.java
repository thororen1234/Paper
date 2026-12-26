package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalDefendVillage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PathfinderGoalDefendVillage/c()/block", "before PathfinderGoalDefendVillage/c()/call c", """
                this.a.setGoalTarget(this.b, org.bukkit.event.entity.EntityTargetEvent.TargetReason.DEFEND_VILLAGE, true); // CraftBukkit - reason
        """);
    }
}
