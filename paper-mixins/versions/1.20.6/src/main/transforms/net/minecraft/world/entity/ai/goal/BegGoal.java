package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BegGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BegGoal/playerHoldingInteresting(Player)/call is", """
                    if (!this.wolf.isTame() && itemStack.is(Items.BONE)) { // Paper - Fix MC-84789
        """);
    }
}
