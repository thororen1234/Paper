package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LodestoneTracker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "LodestoneTracker/tick(ServerLevel)/use PoiTypes",
            //?} else {
            /*"after LodestoneTracker/tick(ServerLevel)/blockPos", "after LodestoneTracker/tick(ServerLevel)/call getPoiManager",
            *///?}
            """
                        return world.isInWorldBounds(blockPos) && (!world.hasChunkAt(blockPos) || world.getPoiManager().existsAtPosition(PoiTypes.LODESTONE, blockPos)) // Paper - Prevent compass from loading chunks
        """);
    }
}
