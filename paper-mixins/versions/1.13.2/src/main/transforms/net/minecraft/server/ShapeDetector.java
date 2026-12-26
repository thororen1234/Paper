package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShapeDetector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ShapeDetector/ShapeDetectorCollection/d()", """
                public final int getWidth() { return this.d(); } // Paper - OBFHELPER
        """);
    }
}
