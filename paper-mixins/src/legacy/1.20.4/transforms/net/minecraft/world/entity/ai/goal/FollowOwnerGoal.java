package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FollowOwnerGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.20.6 {
        /*source.replace("head FollowOwnerGoal/unableToMove()", "tail FollowOwnerGoal/unableToMove()", """
                return this.tamable.isOrderedToSit() || this.tamable.isPassenger() || this.tamable.isLeashed() || this.tamable.leashInfoTag != null; // Paper - Fix MC-173303
        """);
        *///?}
        source.replace("after FollowOwnerGoal/tick()/modifiers", "after FollowOwnerGoal/tick()/float_literal", """
                if (this.tamable.distanceToSqr(this.owner) <= 16 * 16) this.tamable.getLookControl().setLookAt(this.owner, 10.0F, (float) this.tamable.getMaxHeadXRot()); // Paper - Limit pet look distance
        """);
        source.replace("after FollowOwnerGoal/maybeTeleportTo(int, int, int)/plus", "after FollowOwnerGoal/maybeTeleportTo(int, int, int)/call isCancelled", """
                    if (event.isCancelled() || event.getTo() == null) { // Paper
        """);
    }
}
