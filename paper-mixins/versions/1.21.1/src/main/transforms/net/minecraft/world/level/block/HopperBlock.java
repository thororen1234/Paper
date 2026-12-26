package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HopperBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after HopperBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/blockEntity", "after HopperBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/type_cast", """
                    if (blockEntity instanceof HopperBlockEntity && player.openMenu((HopperBlockEntity)blockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.insert("after HopperBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
    }
}
