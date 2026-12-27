package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DropperBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DropperBlock/dispenseFrom(ServerLevel, BlockPos)/less_than", """
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFailedDispenseEvent(world, pos)) // Paper - BlockFailedDispenseEvent is called here
        """);
        source.replace("before DropperBlock/dispenseFrom(ServerLevel, BlockPos)/destinationInventory", "after DropperBlock/dispenseFrom(ServerLevel, BlockPos)/event", """
                            org.bukkit.inventory.Inventory destinationInventory = HopperBlockEntity.getInventory(iinventory);
                            InventoryMoveItemEvent event = new InventoryMoveItemEvent(HopperBlockEntity.getInventory(tileentitydispenser), oitemstack.clone(), destinationInventory, true);
        """);
    }
}
