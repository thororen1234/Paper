package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LodestoneTracker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 26.4.1 {
        source.replace("LodestoneTracker/tick(ServerLevel)/call getPoiManager", """
                    return level.isInWorldBounds(blockPos) && (!level.hasChunkAt(blockPos) || level.getPoiManager().existsAtPosition(PoiTypeIds.LODESTONE, blockPos)) // Paper - Prevent compass from loading chunks
        """);
        //?} else {
        /*source.replace("LodestoneTracker/tick(ServerLevel)/call getPoiManager", """
                    return level.isInWorldBounds(blockPos) && (!level.hasChunkAt(blockPos) || level.getPoiManager().existsAtPosition(PoiTypes.LODESTONE, blockPos)) // Paper - Prevent compass from loading chunks
        """);
        *///?}
    }
}
