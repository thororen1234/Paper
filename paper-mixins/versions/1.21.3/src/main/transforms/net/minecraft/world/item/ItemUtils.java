package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemUtils/onContainerDestroyed(ItemEntity, Iterable<ItemStack>)/stack", """
                    // Paper start - call EntityDropItemEvent
                    contents.forEach(stack -> {
                        ItemEntity droppedItem = new ItemEntity(level, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), stack);
                        org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(itemEntity.getBukkitEntity(), (org.bukkit.entity.Item) droppedItem.getBukkitEntity());
                        if (event.callEvent()) {
                            level.addFreshEntity(droppedItem);
                        }
                    });
                    // Paper end - call EntityDropItemEvent
        """);
    }
}
