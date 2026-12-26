package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WrappedGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WrappedGoal/getFlags()/parameterized_type", """
            public ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<Goal.Flag> getFlags() { // Paper - remove streams from GoalSelector
        """);
    }
}
