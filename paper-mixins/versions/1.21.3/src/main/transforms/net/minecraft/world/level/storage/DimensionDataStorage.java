package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DimensionDataStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DimensionDataStorage/tryWriteAsync(Path, CompoundTag)/use Util", "tail DimensionDataStorage/tryWriteAsync(Path, CompoundTag)", """
                }, Util.DIMENSION_DATA_IO_POOL); // Paper - Separate dimension data IO pool
        """);
    }
}
