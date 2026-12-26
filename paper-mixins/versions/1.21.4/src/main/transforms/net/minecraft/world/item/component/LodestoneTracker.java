package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LodestoneTracker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LodestoneTracker/tick(ServerLevel)/use PoiTypes", """
                        return level.isInWorldBounds(blockPos) && (!level.hasChunkAt(blockPos) || level.getPoiManager().existsAtPosition(PoiTypes.LODESTONE, blockPos)) // Paper - Prevent compass from loading chunks
        """);
    }
}
