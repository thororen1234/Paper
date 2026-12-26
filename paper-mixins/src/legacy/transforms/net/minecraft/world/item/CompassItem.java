package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CompassItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CompassItem/inventoryTick(ItemStack, Level, Entity, int, boolean)/blockPos", "after CompassItem/inventoryTick(ItemStack, Level, Entity, int, boolean)/type_cast",
        //? if >= 1.20.4 {
            """
                            if (!world.isInWorldBounds(blockPos) || (world.hasChunkAt(blockPos) && !((ServerLevel)world).getPoiManager().existsAtPosition(PoiTypes.LODESTONE, blockPos))) { // Paper - Prevent compass from loading chunks
        """);
        //?} else {
        /*    """
                            if (!world.isInWorldBounds(blockPos) || (world.hasChunkAt(blockPos) && !((ServerLevel)world).getPoiManager().existsAtPosition(PoiTypes.LODESTONE, blockPos))) { // Paper
        """);
        *///?}
    }
}
