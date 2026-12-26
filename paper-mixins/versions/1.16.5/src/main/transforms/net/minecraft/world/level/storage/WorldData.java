package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail WorldData/d()", """
            default float getSpawnAngle() { return d(); } // Paper - OBFHELPER
        """);
    }
}
