package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeaconBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BeaconBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/if", "after BeaconBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu",
        //? if >= 1.21.4 {
            """
                if (!level.isClientSide && level.getBlockEntity(pos) instanceof BeaconBlockEntity beaconBlockEntity && player.openMenu(beaconBlockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        //?} else {
        /*    """
                if (!world.isClientSide && world.getBlockEntity(pos) instanceof BeaconBlockEntity beaconBlockEntity && player.openMenu(beaconBlockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        *///?}
    }
}
