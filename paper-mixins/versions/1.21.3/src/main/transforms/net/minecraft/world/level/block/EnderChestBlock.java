package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderChestBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/use blockPos", """
                    if (world.getBlockState(blockPos).isRedstoneConductor(world, blockPos)) { // Paper - diff on change; make sure that EnderChest#isBlocked uses the same logic
        """);
        source.replace("before EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/serverLevel", "after EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                        // Paper start - Fix InventoryOpenEvent cancellation - moved up;
                        playerEnderChestContainer.setActiveChest(enderChestBlockEntity); // Needs to happen before ChestMenu.threeRows as it is required for opening animations
                        if (world instanceof ServerLevel serverLevel && player.openMenu(
                            new SimpleMenuProvider((i, inventory, playerx) -> ChestMenu.threeRows(i, inventory, playerEnderChestContainer), CONTAINER_TITLE)
                        ).isPresent()) {
                        // Paper end - Fix InventoryOpenEvent cancellation - moved up;
                            // Paper - Fix InventoryOpenEvent cancellation - moved up;
        """);
    }
}
