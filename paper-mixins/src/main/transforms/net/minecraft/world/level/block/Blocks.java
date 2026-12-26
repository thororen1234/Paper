package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Blocks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Blocks/access BLOCK", """
                    // Paper start - Perf: Optimize block state cache initialization
                    // initCache of the first state of every block runs directly (to make sure Blocks is always called here) before the rest are put off-thread
                    final java.util.List<BlockState> statesToInit = new java.util.ArrayList<>();
        """);
        source.insert("before Blocks/call getPossibleStates", "                boolean first = true;\n");
        source.replace("Blocks/call initCache", """
                            if (first) {
                                first = false;
                                state.initCache();
                            } else {
                                statesToInit.add(state);
                            }
        """);
        source.insert("after Blocks/enhanced_for_loop [2/3]", """
                    // Make sure this stays as a method reference, else the synthetic lambda method makes this blow up
                    statesToInit.parallelStream().forEach(BlockBehaviour.BlockStateBase::initCache);
                    // Paper end - Perf: Optimize block state cache initialization
        """);
    }
}
