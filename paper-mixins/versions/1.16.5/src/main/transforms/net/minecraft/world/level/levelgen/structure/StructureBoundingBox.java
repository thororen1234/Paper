package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureBoundingBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before StructureBoundingBox/a", "after StructureBoundingBox/f", """
            public int a; public final int getMinX() { return this.a; } // Paper - OBFHELPER
            public int b; public final int getMinY() { return this.b; } // Paper - OBFHELPER
            public int c; public final int getMinZ() { return this.c; } // Paper - OBFHELPER
            public int d; public final int getMaxX() { return this.d; } // Paper - OBFHELPER
            public int e; public final int getMaxY() { return this.e; } // Paper - OBFHELPER
            public int f; public final int getMaxZ() { return this.f; } // Paper - OBFHELPER
        """);
        source.insert("before StructureBoundingBox/b(StructureBoundingBox)", """
            public final boolean intersects(StructureBoundingBox boundingBox) { return this.b(boundingBox); } // Paper - OBFHELPER
        """);
        source.insert("before StructureBoundingBox/b(BaseBlockPosition)", """
            public final boolean hasPoint(BaseBlockPosition baseblockposition) { return this.b(baseblockposition); } // Paper - OBFHELPER
        """);
    }
}
