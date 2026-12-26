package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WrappedGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WrappedGoal/getFlags()", "after WrappedGoal/getFlags()/use Goal", """
            // Paper start - remove streams from pathfindergoalselector
            public ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<Goal.Flag> getFlags() {
        """);
        source.insert("tail WrappedGoal/getFlags()", """
                // Paper end - remove streams from pathfindergoalselector
        """);
    }
}
