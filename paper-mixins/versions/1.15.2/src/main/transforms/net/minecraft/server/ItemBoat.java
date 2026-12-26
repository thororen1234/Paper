package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemBoat/a(World, EntityHuman, EnumHand)/entityboat", """
                        // CraftBukkit start - Boat placement
                        MovingObjectPositionBlock movingobjectpositionblock = (MovingObjectPositionBlock) movingobjectposition;
                        org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(entityhuman, org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK, movingobjectpositionblock.getBlockPosition(), movingobjectpositionblock.getDirection(), itemstack, enumhand);

                        if (event.isCancelled()) {
                            return new InteractionResultWrapper(EnumInteractionResult.PASS, itemstack);
                        }
                        // CraftBukkit end
        """);
        source.replace("ItemBoat/a(World, EntityHuman, EnumHand)/call addEntity", """
                                // CraftBukkit start
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPlaceEvent(world, movingobjectpositionblock.getBlockPosition(), movingobjectpositionblock.getDirection(), entityhuman, entityboat).isCancelled()) {
                                    return InteractionResultWrapper.fail(itemstack);
                                }

                                if (!world.addEntity(entityboat)) {
                                    return new InteractionResultWrapper(EnumInteractionResult.PASS, itemstack);
                                }
                                // CraftBukkit end
        """);
    }
}
