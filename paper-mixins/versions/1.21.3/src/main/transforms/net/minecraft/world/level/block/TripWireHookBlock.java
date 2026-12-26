package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TripWireHookBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/block [12/17]", """
                        if (world.getBlockState(pos).getBlock() == Blocks.TRIPWIRE_HOOK) // Paper - Validate tripwire hook placement before update
        """);
    }
}
