package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemBoat/a(World, EntityHuman, EnumHand)/blockposition", """
                        // CraftBukkit start - Boat placement
                        org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(entityhuman, org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK, movingobjectposition.getBlockPosition(), movingobjectposition.direction, itemstack, enumhand);

                        if (event.isCancelled()) {
                            return new InteractionResultWrapper(EnumInteractionResult.PASS, itemstack);
                        }
                        // CraftBukkit end
        """);
        source.replace("ItemBoat/a(World, EntityHuman, EnumHand)/call addEntity", """
                                if (!world.addEntity(entityboat)) return new InteractionResultWrapper(EnumInteractionResult.PASS, itemstack); // CraftBukkit
        """);
    }
}
