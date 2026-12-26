package io.papermc.paper.transforms.net.minecraft.world.entity.ai.targeting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TargetingConditions implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.21.1 {
        /*source.replace("TargetingConditions/range", """
            public double range = -1.0; // Paper - public
        """);
        *///?}
        source.replace("after TargetingConditions/test(LivingEntity, LivingEntity)/d", "after TargetingConditions/test(LivingEntity, LivingEntity)/e", """
                            double e = Math.max((this.useFollowRange ? this.getFollowRange(baseEntity) : this.range) * d, 2.0); // Paper - Fix MC-145656
        """);
        source.insert("tail TargetingConditions", """

            // Paper start - Fix MC-145656
            private boolean useFollowRange = false;

            public TargetingConditions useFollowRange() {
                this.useFollowRange = true;
                return this;
            }

            private double getFollowRange(LivingEntity entityliving) {
                net.minecraft.world.entity.ai.attributes.AttributeInstance attributeinstance = entityliving.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
                return attributeinstance == null ? 16.0D : attributeinstance.getValue();
            }
            // Paper end - Fix MC-145656
        """);
    }
}
