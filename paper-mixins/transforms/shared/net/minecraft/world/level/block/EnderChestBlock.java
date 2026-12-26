package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderChestBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call getBlockState", """
                    if (level.getBlockState(above).isRedstoneConductor(level, above)) { // Paper - diff on change; make sure that EnderChest#isBlocked uses the same logic
        """);
        source.replace("before EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/serverLevel", "after EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                    // Paper start - Fix InventoryOpenEvent cancellation - moved up;
                    container.setActiveChest(enderChest); // Needs to happen before ChestMenu.threeRows as it is required for opening animations
                    if (level instanceof ServerLevel serverLevel && player.openMenu(
                        new SimpleMenuProvider((containerId, inventory, p) -> ChestMenu.threeRows(containerId, inventory, container), CONTAINER_TITLE)
                    ).isPresent()) {
                    // Paper end - Fix InventoryOpenEvent cancellation - moved up;
        """);
    }
}
