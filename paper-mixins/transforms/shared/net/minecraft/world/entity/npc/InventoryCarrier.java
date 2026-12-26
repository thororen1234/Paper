package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryCarrier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before InventoryCarrier/pickUpItem(ServerLevel, Mob, InventoryCarrier, ItemEntity)/call onItemPickup", """
                    // CraftBukkit start
                    ItemStack remaining = new SimpleContainer(inventory).addItem(itemStack);
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(mob, itemEntity, remaining.getCount()).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end

        """);
        source.replace("InventoryCarrier/pickUpItem(ServerLevel, Mob, InventoryCarrier, ItemEntity)/call discard", """
                        itemEntity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
