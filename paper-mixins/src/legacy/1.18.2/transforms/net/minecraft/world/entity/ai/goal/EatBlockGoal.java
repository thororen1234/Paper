package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EatBlockGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EatBlockGoal/tick()/if [5/5]", "before EatBlockGoal/tick()/call getId", """
                            if (!CraftEventFactory.callEntityChangeBlockEvent(this.mob, blockposition1, Blocks.DIRT.defaultBlockState(), !this.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)).isCancelled()) { // Paper - Fix wrong block state
        """);
    }
}
