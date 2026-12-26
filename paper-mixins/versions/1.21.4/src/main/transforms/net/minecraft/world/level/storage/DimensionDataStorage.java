package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DimensionDataStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DimensionDataStorage/scheduleSave()/greater_than", """
                    if (false && size > i) { // Paper - Separate dimension data IO pool; just throw them into the fixed pool queue
        """);
        source.replace("after DimensionDataStorage/scheduleSave()/call stream", "after DimensionDataStorage/scheduleSave()/call map", """
                                        .map(entry -> CompletableFuture.runAsync(() -> tryWrite(entry.getKey(), entry.getValue()), Util.DIMENSION_DATA_IO_POOL)) // Paper - Separate dimension data IO pool
        """);
    }
}
