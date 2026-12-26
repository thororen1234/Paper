package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StonecutterBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StonecutterBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/use pos", """
                    if (player.openMenu(state.getMenuProvider(world, pos)).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.insert("after StonecutterBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/use Stats", """
                    } // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
