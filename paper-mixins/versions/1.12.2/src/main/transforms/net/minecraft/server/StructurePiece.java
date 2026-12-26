package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructurePiece implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StructurePiece/d()", """
            public StructureBoundingBox getBoundingBox() { return d(); } // Paper - OBFHELPER
        """);
    }
}
