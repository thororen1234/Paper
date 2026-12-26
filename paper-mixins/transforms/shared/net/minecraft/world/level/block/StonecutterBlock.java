package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StonecutterBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StonecutterBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                    if (player.openMenu(state.getMenuProvider(level, pos)).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.insert("after StonecutterBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call awardStat", """
                    } // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
