package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SwellGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SwellGoal/start()", """
            // Paper start - Fix MC-179072
            @Override
            public boolean canContinueToUse() {
                return !net.minecraft.world.entity.EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(this.creeper.getTarget()) && this.canUse();
            }
            // Paper end


        """);
    }
}
