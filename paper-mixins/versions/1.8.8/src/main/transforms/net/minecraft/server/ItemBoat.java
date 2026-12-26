package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemBoat/a(ItemStack, World, EntityHuman)/call getType", """
                            // CraftBukkit start - Boat placement
                            org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(entityhuman, org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK, blockposition, movingobjectposition.direction, itemstack);

                            if (event.isCancelled()) {
                                return itemstack;
                            }
                            // CraftBukkit end

        """);
    }
}
