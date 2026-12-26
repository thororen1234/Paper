package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.11.2 {
            "before ItemBoat/a(World, EntityHuman, EnumHand)/call a",
            //?} else {
            /*"before ItemBoat/a(ItemStack, World, EntityHuman, EnumHand)/call getType",
            *///?}
            """
                        // CraftBukkit start - Boat placement
                        org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(entityhuman, org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK, movingobjectposition.a(), movingobjectposition.direction, itemstack, enumhand);

                        if (event.isCancelled()) {
                            return new InteractionResultWrapper(EnumInteractionResult.PASS, itemstack);
                        }
                        // CraftBukkit end
        """);
        //? if >= 1.11.2 {
        source.replace("ItemBoat/a(World, EntityHuman, EnumHand)/call addEntity", """
                                if (!world.addEntity(entityboat)) return new InteractionResultWrapper(EnumInteractionResult.PASS, itemstack); // CraftBukkit
        """);
        //?}
    }
}
