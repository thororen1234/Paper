package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FollowOwnerGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after FollowOwnerGoal/tick()/modifiers", "after FollowOwnerGoal/tick()/float_literal", """
                if (this.tamable.distanceToSqr(this.owner) <= 16 * 16) this.tamable.getLookControl().setLookAt(this.owner, 10.0F, (float) this.tamable.getMaxHeadXRot()); // Paper
        """);
    }
}
