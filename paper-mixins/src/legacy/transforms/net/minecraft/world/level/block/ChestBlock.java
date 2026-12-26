package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChestBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.1 {
        source.replace("before ChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/not_equal_to", "after ChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                    if (itileinventory != null && player.openMenu(itileinventory).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        //?}
        source.insert("head ChestBlock/isCatSittingOnChest(LevelAccessor, BlockPos)", """
                // Paper start - Option to disable chest cat detection
                if (world.getMinecraftWorld().paperConfig().entities.behavior.disableChestCatDetection) {
                    return false;
                }
                // Paper end - Option to disable chest cat detection
        """);
    }
}
