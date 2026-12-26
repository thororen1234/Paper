package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OwnerHurtTargetGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("OwnerHurtTargetGoal/start()/access mob", """
                this.mob.setTarget(this.ownerLastHurt, org.bukkit.event.entity.EntityTargetEvent.TargetReason.OWNER_ATTACKED_TARGET, true); // CraftBukkit - reason
        """);
    }
}
