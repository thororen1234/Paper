package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemWaterLily implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.14.4 {
            "after ItemWaterLily/a(World, EntityHuman, EnumHand)/call isEmpty",
            //?} else {
            /*"after ItemWaterLily/a(World, EntityHuman, EnumHand)/call c",
            *///?}
            """
                            // CraftBukkit start - special case for handling block placement with water lilies
                            org.bukkit.block.BlockState blockstate = org.bukkit.craftbukkit.block.CraftBlockState.getBlockState(world, blockposition1);
        """);
        source.insert("before ItemWaterLily/a(World, EntityHuman, EnumHand)/instance_of", """
                            org.bukkit.event.block.BlockPlaceEvent placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPlaceEvent(world, entityhuman, enumhand, blockstate, blockposition.getX(), blockposition.getY(), blockposition.getZ());
                            if (placeEvent != null && (placeEvent.isCancelled() || !placeEvent.canBuild())) {
                                blockstate.update(true, false);
                                return new InteractionResultWrapper(EnumInteractionResult.PASS, itemstack);
                            }
                            // CraftBukkit end
        """);
    }
}
