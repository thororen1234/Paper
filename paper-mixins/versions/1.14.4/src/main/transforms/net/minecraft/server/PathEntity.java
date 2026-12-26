package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PathEntity/a", """
            private final List<PathPoint> a; public List<PathPoint> getPoints() { return a; } // Paper - OBFHELPER
        """);
        source.replace("after PathEntity/c", "after PathEntity/e", """
            private int e; public int getNextIndex() { return this.e; } // Paper - OBFHELPER
        """);
        source.insert("after PathEntity/h", """
            public boolean hasNext() { return getNextIndex() < getPoints().size(); } // Paper
        """);
        source.replace("before PathEntity/c()", "head PathEntity/c()/block", """
            public PathPoint getFinalPoint() { return c(); } @Nullable public PathPoint c() { // Paper - OBFHELPER
        """);
        source.replace("before PathEntity/g()", "head PathEntity/g()", """
            public Vec3D getNext() { return g(); } public Vec3D g() { // Paper - OBFHELPER
        """);
    }
}
