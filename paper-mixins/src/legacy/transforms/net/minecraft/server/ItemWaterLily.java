package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemWaterLily implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.11.2 {
            "after ItemWaterLily/a(World, EntityHuman, EnumHand)/call get",
            //?} else {
            /*"after ItemWaterLily/a(ItemStack, World, EntityHuman, EnumHand)/call get",
            *///?}
            """
                            // CraftBukkit start - special case for handling block placement with water lilies
                            org.bukkit.block.BlockState blockstate = org.bukkit.craftbukkit.block.CraftBlockState.getBlockState(world, blockposition1.getX(), blockposition1.getY(), blockposition1.getZ());
        """);
        source.insert(
            //? if >= 1.12.2 {
            "before ItemWaterLily/a(World, EntityHuman, EnumHand)/instance_of",
            //?} else if >= 1.11.2 {
            /*"after ItemWaterLily/a(World, EntityHuman, EnumHand)/call getBlockData",
            *///?} else {
            /*"after ItemWaterLily/a(ItemStack, World, EntityHuman, EnumHand)/call getBlockData",
            *///?}
            """
                            org.bukkit.event.block.BlockPlaceEvent placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPlaceEvent(world, entityhuman, enumhand, blockstate, blockposition.getX(), blockposition.getY(), blockposition.getZ());
                            if (placeEvent != null && (placeEvent.isCancelled() || !placeEvent.canBuild())) {
                                blockstate.update(true, false);
                                return new InteractionResultWrapper(EnumInteractionResult.PASS, itemstack);
                            }
                            // CraftBukkit end
        """);
    }
}
