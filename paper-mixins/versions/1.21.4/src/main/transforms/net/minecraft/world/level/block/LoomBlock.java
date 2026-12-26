package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LoomBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before LoomBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/if", "after LoomBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/use pos", """
                if (!level.isClientSide && player.openMenu(state.getMenuProvider(level, pos)).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
