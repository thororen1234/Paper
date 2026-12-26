package io.papermc.paper.transforms.net.minecraft.world.entity.ai.targeting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderTargetCondition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access EntityLiving", """
        import net.minecraft.world.entity.ai.attributes.AttributeModifiable;
        import net.minecraft.world.entity.ai.attributes.GenericAttributes;
        """);
        source.replace("after PathfinderTargetCondition/a(EntityLiving, EntityLiving)/d0", "after PathfinderTargetCondition/a(EntityLiving, EntityLiving)/d1", """
                            double d1 = Math.max((useFollowRange ? getFollowRange(entityliving) : this.b) * d0, 2.0D); // Paper
        """);
        source.insert("tail PathfinderTargetCondition", """

            // Paper start
            private boolean useFollowRange = false;

            public PathfinderTargetCondition useFollowRange() {
                this.useFollowRange = true;
                return this;
            }

            private double getFollowRange(EntityLiving entityliving) {
                AttributeModifiable attributeinstance = entityliving.getAttributeInstance(GenericAttributes.FOLLOW_RANGE);
                return attributeinstance == null ? 16.0D : attributeinstance.getValue();
            }
            // Paper end
        """);
    }
}
