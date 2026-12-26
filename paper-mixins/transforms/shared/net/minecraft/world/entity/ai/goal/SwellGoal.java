package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SwellGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SwellGoal/start()", "\n");
        source.replace("SwellGoal/tick()/call distanceToSqr", """
                    if (this.creeper.distanceToSqr(this.target) > 49.0 || !net.minecraft.world.entity.EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(this.target)) { // Paper - Fix MC-179072 - consider creative / spectator players as out of reach
        """);
    }
}
