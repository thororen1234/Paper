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
        source.replace("head Vec3i/equals(Object)", "after Vec3i/equals(Object)/other", """
            public final boolean equals(Object other) { // Paper - Perf: Final for inline
        """);
        source.replace("head Vec3i/hashCode()", "after Vec3i/hashCode()/modifiers", """
            public final int hashCode() { // Paper - Perf: Final for inline
        """);
        source.replace("before Vec3i/getX()", "after Vec3i/getX()/modifiers", """
            public final int getX() { // Paper - Perf: Final for inline
        """);
        source.replace("before Vec3i/getY()", "after Vec3i/getY()/modifiers", """
            public final int getY() { // Paper - Perf: Final for inline
        """);
        source.replace("before Vec3i/getZ()", "after Vec3i/getZ()/modifiers", """
            public final int getZ() { // Paper - Perf: Final for inline
        """);
        source.insert("tail Vec3i", """

            // Paper start - Perf: Optimize isInWorldBounds
            public final boolean isInsideBuildHeightAndWorldBoundsHorizontal(final net.minecraft.world.level.LevelHeightAccessor levelHeightAccessor) {
                return this.getX() >= -30000000 && this.getZ() >= -30000000 && this.getX() < 30000000 && this.getZ() < 30000000 && !levelHeightAccessor.isOutsideBuildHeight(this.getY());
            }
            // Paper end - Perf: Optimize isInWorldBounds
        """);
    }
}
