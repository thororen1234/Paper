package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PathEntity/a", """
            private final PathPoint[] a; public PathPoint[] getPoints() { return a; } // Paper - OBFHELPER
        """);
        source.replace("after PathEntity/d", "after PathEntity/f", """
            private int e; public int getNextIndex() { return e; } // Paper - OBFHELPER
            private int f; public int getPathCount() { return f; } // Paper - OBFHELPER
            public boolean hasNext() { return getNextIndex() < getPathCount(); } // Paper
        """);
        source.replace("head PathEntity/c()", "head PathEntity/c()/block", """
            public PathPoint getFinalPoint() { return c(); } @Nullable public PathPoint c() { // Paper - OBFHELPER
        """);
        source.replace("before PathEntity/f()", "head PathEntity/f()", """
            public Vec3D getNext() { return f(); } public Vec3D f() { // Paper - OBFHELPER
        """);
    }
}
