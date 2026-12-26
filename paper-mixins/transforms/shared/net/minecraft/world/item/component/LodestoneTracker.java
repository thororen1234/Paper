package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LodestoneTracker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("LodestoneTracker/tick(ServerLevel)/call getPoiManager", """
                        return level.isInWorldBounds(blockPos) && (!level.hasChunkAt(blockPos) || level.getPoiManager().existsAtPosition(PoiTypes.LODESTONE, blockPos)) // Paper - Prevent compass from loading chunks
            """);
        } else {
            source.replace("LodestoneTracker/tick(ServerLevel)/call getPoiManager", """
                        return level.isInWorldBounds(blockPos) && (!level.hasChunkAt(blockPos) || level.getPoiManager().existsAtPosition(PoiTypeIds.LODESTONE, blockPos)) // Paper - Prevent compass from loading chunks
            """);
        }
    }
}
