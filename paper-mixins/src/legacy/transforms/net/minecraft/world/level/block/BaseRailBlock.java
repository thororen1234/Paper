package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseRailBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BaseRailBlock/updateState(BlockState, Level, BlockPos, boolean)/call neighborChanged",
        //? if >= 1.20.4 {
            """
                    state = world.getBlockState(pos); // Paper - Fix some rails connecting improperly
        """);
        //?} else {
        /*    """
                    state = world.getBlockState(pos); // Paper - don't desync, update again
        """);
        *///?}
    }
}
