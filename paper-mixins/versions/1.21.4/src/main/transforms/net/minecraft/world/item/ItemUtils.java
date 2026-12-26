package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemUtils/onContainerDestroyed(ItemEntity, Iterable<ItemStack>)/call getX", """
                    // Paper start - call EntityDropItemEvent
                    contents.forEach(itemStack -> {
                        ItemEntity droppedItem = new ItemEntity(level, container.getX(), container.getY(), container.getZ(), itemStack);
                        org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(container.getBukkitEntity(), (org.bukkit.entity.Item) droppedItem.getBukkitEntity());
                        if (event.callEvent()) {
                            level.addFreshEntity(droppedItem);
                        }
                    });
                    // Paper end - call EntityDropItemEvent
        """);
    }
}
