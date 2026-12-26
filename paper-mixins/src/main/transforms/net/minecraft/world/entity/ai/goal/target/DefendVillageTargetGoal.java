package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefendVillageTargetGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DefendVillageTargetGoal/start()/call setTarget", """
                this.golem.setTarget(this.potentialTarget, org.bukkit.event.entity.EntityTargetEvent.TargetReason.DEFEND_VILLAGE); // CraftBukkit - reason
        """);
    }
}
