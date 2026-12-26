package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WrappedGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WrappedGoal/getFlags()", "head WrappedGoal/getFlags()/block", """
            // Paper start - remove streams from pathfindergoalselector
            public com.destroystokyo.paper.util.set.OptimizedSmallEnumSet<Goal.Flag> getFlags() {
        """);
        source.insert("tail WrappedGoal/getFlags()", """
                // Paper end - remove streams from pathfindergoalselector
        """);
    }
}
