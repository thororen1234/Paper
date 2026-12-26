package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LoomBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LoomBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/access SUCCESS", "after LoomBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                } else if (player.openMenu(state.getMenuProvider(world, pos)).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.replace("after LoomBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call awardStat", "after LoomBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/access CONSUME", "");
        source.insert("tail LoomBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)", """
                return InteractionResult.CONSUME; // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
