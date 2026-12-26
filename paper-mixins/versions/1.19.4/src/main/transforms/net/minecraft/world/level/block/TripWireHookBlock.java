package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TripWireHookBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)", """
                // Paper start - fix tripwire inconsistency
                this.calculateState(world, pos, state, beingRemoved, flag1, i, iblockdata1, false);
            }

            public void calculateState(Level world, BlockPos pos, BlockState state, boolean beingRemoved, boolean flag1, int i, @Nullable BlockState iblockdata1, boolean tripWireBeingRemoved) {
                // Paper end
        """);
        source.insert("after TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/or_assignment", """
                        if (k != i || !tripWireBeingRemoved || !flag6) // Paper - don't update the tripwire again if being removed and not disarmed
        """);
        source.insert("head TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/block [11/16]", """
                    if (world.getBlockState(pos).getBlock() == Blocks.TRIPWIRE_HOOK) // Paper - validate
        """);
    }
}
