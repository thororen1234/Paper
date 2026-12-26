package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureStart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StructureStart/b()", """
            public StructureBoundingBox getBoundingBox() { return b(); } // Paper - OBFHELPER
        """);
        source.insert("before StructureStart/c()", """
            public List<StructurePiece> getStructurePieces() { return c(); } // Paper - OBFHELPER
        """);
        source.replace("before StructureStart/a()", "head StructureStart/a()", """
            public boolean isSizeable() { return a(); } public boolean a() { // Paper - OBFHELPER
        """);
    }
}
