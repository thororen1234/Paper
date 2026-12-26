package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FollowOwnerGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FollowOwnerGoal/tick()/type_cast", """
                    if (this.tamable.distanceToSqr(this.owner) <= 16 * 16) this.tamable.getLookControl().setLookAt(this.owner, 10.0F, (float)this.tamable.getMaxHeadXRot()); // Paper - Limit pet look distance
        """);
    }
}
