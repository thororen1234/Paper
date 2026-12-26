package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderTargetCondition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PathfinderTargetCondition/a(EntityLiving, EntityLiving)/d0", "after PathfinderTargetCondition/a(EntityLiving, EntityLiving)/d1", """
                            double d1 = (useFollowRange ? getFollowRange(entityliving) : this.b) * d0; // Paper
        """);
        source.insert("tail PathfinderTargetCondition", """

            // Paper start
            private boolean useFollowRange = false;

            public PathfinderTargetCondition useFollowRange() {
                this.useFollowRange = true;
                return this;
            }

            private double getFollowRange(EntityLiving entityliving) {
                AttributeInstance attributeinstance = entityliving.getAttributeInstance(GenericAttributes.FOLLOW_RANGE);
                return attributeinstance == null ? 16.0D : attributeinstance.getValue();
            }
            // Paper end
        """);
    }
}
