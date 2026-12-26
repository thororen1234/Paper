package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataPalette implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail DataPalette/a(T)", """
            default int getOrCreateIdFor(T object) { return this.a(object); } // Paper - OBFHELPER
        """);
        source.insert("before DataPalette/a(int)", """
            @Nullable default T getObject(int dataBits) { return this.a(dataBits); } // Paper - OBFHELPER
        """);
    }
}
