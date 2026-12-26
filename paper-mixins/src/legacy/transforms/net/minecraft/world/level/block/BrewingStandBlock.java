package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrewingStandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BrewingStandBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/if", "after BrewingStandBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu",
        //? if >= 1.21.4 {
            """
                if (!level.isClientSide && level.getBlockEntity(pos) instanceof BrewingStandBlockEntity brewingStandBlockEntity && player.openMenu(brewingStandBlockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        //?} else {
        /*    """
                if (!world.isClientSide && world.getBlockEntity(pos) instanceof BrewingStandBlockEntity brewingStandBlockEntity && player.openMenu(brewingStandBlockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        *///?}
    }
}
