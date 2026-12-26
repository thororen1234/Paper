package io.papermc.paper.transforms.net.minecraft.world.level.redstone;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefaultRedstoneWireEvaluator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DefaultRedstoneWireEvaluator/calculateTargetStrength(Level, BlockPos)", "after DefaultRedstoneWireEvaluator/calculateTargetStrength(Level, BlockPos)/pos", """
            public int calculateTargetStrength(Level world, BlockPos pos) { // Paper - Optimize redstone
        """);
    }
}
