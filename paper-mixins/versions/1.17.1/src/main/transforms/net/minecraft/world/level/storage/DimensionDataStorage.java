package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DimensionDataStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DimensionDataStorage/readTagFromDisk(String, int)/var15", """
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(var15); // Paper
        """);
    }
}
