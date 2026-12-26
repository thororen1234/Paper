package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefendVillageTargetGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head DefendVillageTargetGoal/start()/block", "after DefendVillageTargetGoal/start()/use this", """
                this.golem.setTarget(this.potentialTarget, org.bukkit.event.entity.EntityTargetEvent.TargetReason.DEFEND_VILLAGE, true); // CraftBukkit - reason
        """);
    }
}
