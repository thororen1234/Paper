package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HopperBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before HopperBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call isClientSide", "after HopperBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                if (!level.isClientSide() && level.getBlockEntity(pos) instanceof HopperBlockEntity hopper && player.openMenu(hopper).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.insert("before HopperBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call getBlockEntity", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
    }
}
