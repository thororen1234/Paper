package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BarrelBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BarrelBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call getBlockEntity", "after BarrelBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                if (level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof BarrelBlockEntity barrelBlockEntity && player.openMenu(barrelBlockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
