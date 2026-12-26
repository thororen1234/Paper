package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureBoundingBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before StructureBoundingBox/a", "after StructureBoundingBox/f", """
            public int a; // Paper - If changes, verify low/high getters
            public int b; // Paper - If changes, verify low/high getters
            public int c; // Paper - If changes, verify low/high getters
            public int d; // Paper - If changes, verify low/high getters
            public int e; // Paper - If changes, verify low/high getters
            public int f; // Paper - If changes, verify low/high getters
            public BaseBlockPosition getLowPosition() { return new BaseBlockPosition(a, b, c); } // Paper
            public BaseBlockPosition getHighPosition() { return new BaseBlockPosition(d, e, f); } // Paper
        """);
        source.insert("before StructureBoundingBox/b(BaseBlockPosition)", """
            public boolean contains(BaseBlockPosition baseblockposition) { return b(baseblockposition); } // Paper - OBFHELPER
        """);
    }
}
