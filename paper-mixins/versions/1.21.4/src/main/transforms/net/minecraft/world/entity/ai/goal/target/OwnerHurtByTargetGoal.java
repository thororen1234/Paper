package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OwnerHurtByTargetGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("OwnerHurtByTargetGoal/start()/access mob", """
                this.mob.setTarget(this.ownerLastHurtBy, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_OWNER, true); // CraftBukkit - reason
        """);
    }
}
