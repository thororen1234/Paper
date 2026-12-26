package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WrappedGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.1 {
        source.replace("head WrappedGoal/getFlags()", "head WrappedGoal/getFlags()/block", """
            // Paper start - remove streams from pathfindergoalselector
            public ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<Goal.Flag> getFlags() {
        """);
        //?} else if >= 1.18.2 {
        /*source.replace("head WrappedGoal/getFlags()", "head WrappedGoal/getFlags()/block", """
            // Paper start - remove streams from pathfindergoalselector
            public com.destroystokyo.paper.util.set.OptimizedSmallEnumSet<Goal.Flag> getFlags() {
        """);
        *///?} else {
        /*source.replace("before WrappedGoal/getFlags()", "head WrappedGoal/getFlags()/block", """
            // Paper start - remove streams from pathfindergoalselector
            public com.destroystokyo.paper.util.set.OptimizedSmallEnumSet<Goal.Flag> getFlags() {
        """);
        *///?}
        source.insert("tail WrappedGoal/getFlags()", """
                // Paper end - remove streams from pathfindergoalselector
        """);
    }
}
