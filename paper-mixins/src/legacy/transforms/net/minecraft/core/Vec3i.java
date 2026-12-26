package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Vec3i implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Vec3i/x", "after Vec3i/z", """
            protected int x; // Paper - Perf: Manually inline methods in BlockPosition; protected
            protected int y; // Paper - Perf: Manually inline methods in BlockPosition; protected
            protected int z; // Paper - Perf: Manually inline methods in BlockPosition; protected
        """);
        source.insert("before Vec3i/<init>(int, int, int)", """
            // Paper start
            public final boolean isInsideBuildHeightAndWorldBoundsHorizontal(net.minecraft.world.level.LevelHeightAccessor levelHeightAccessor) {
                return getX() >= -30000000 && getZ() >= -30000000 && getX() < 30000000 && getZ() < 30000000 && !levelHeightAccessor.isOutsideBuildHeight(getY());
            }
            // Paper end

        """);
        source.replace("head Vec3i/equals(Object)", "head Vec3i/equals(Object)/block", """
            public final boolean equals(Object object) { // Paper - Perf: Final for inline
        """);
        source.replace("head Vec3i/hashCode()", "head Vec3i/hashCode()/block", """
            public final int hashCode() { // Paper - Perf: Final for inline
        """);
        source.replace("before Vec3i/getX()", "head Vec3i/getX()", """
            public final int getX() { // Paper - Perf: Final for inline
        """);
        source.replace("before Vec3i/getY()", "head Vec3i/getY()", """
            public final int getY() { // Paper - Perf: Final for inline
        """);
        source.replace("before Vec3i/getZ()", "head Vec3i/getZ()", """
            public final int getZ() { // Paper - Perf: Final for inline
        """);
    }
}
