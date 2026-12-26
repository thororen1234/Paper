package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SitWhenOrderedToGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SitWhenOrderedToGoal/canUse()/call isTame", "before SitWhenOrderedToGoal/canUse()/call isInWaterOrBubble", """
                    return this.mob.isOrderedToSit() && this.mob.getTarget() == null; // CraftBukkit - Allow sitting for wild animals
        """);
    }
}
