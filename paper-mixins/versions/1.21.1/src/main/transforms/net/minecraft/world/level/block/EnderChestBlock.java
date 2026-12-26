package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderChestBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/blockPos", "after EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call getBlockState", """
                    if (world.getBlockState(blockPos).isRedstoneConductor(world, blockPos)) { // Paper - diff on change; make sure that EnderChest#isBlocked uses the same logic
        """);
        source.replace("before EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", "before EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/i", """
                        // Paper start - Fix InventoryOpenEvent cancellation
                        if (player.openMenu(
        """);
        source.replace("after EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/i", "after EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/boolean_literal", """
                        ).isPresent()) {
                            player.awardStat(Stats.OPEN_ENDERCHEST);
                            PiglinAi.angerNearbyPiglins(player, true);
                        }
                        // Paper end - Fix InventoryOpenEvent cancellation
        """);
    }
}
