package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Vec3i implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Vec3i/x", "after Vec3i/z", """
            protected int x; // Paper - Perf: Manually inline methods in BlockPos; protected
            protected int y; // Paper - Perf: Manually inline methods in BlockPos; protected
            protected int z; // Paper - Perf: Manually inline methods in BlockPos; protected
        """);
        source.replace("Vec3i/equals(Object)/o", "    public final boolean equals(final Object o) { // Paper - Perf: Final for inline\n");
        source.replace("Vec3i/hashCode()/primitive_type", "    public final int hashCode() { // Paper - Perf: Final for inline\n");
        source.replace("Vec3i/getX()/modifiers", "    public final int getX() { // Paper - Perf: Final for inline\n");
        source.replace("Vec3i/getY()/modifiers", "    public final int getY() { // Paper - Perf: Final for inline\n");
        source.replace("Vec3i/getZ()/modifiers", "    public final int getZ() { // Paper - Perf: Final for inline\n");
        source.insert("after Vec3i/toShortString()", """

            // Paper start - Perf: Optimize isInWorldBounds
            public final boolean isInsideBuildHeightAndWorldBoundsHorizontal(final net.minecraft.world.level.LevelHeightAccessor levelHeightAccessor) {
                int maxSize = net.minecraft.world.level.Level.MAX_LEVEL_SIZE;
                return this.getX() >= -maxSize && this.getZ() >= -maxSize && this.getX() < maxSize && this.getZ() < maxSize && !levelHeightAccessor.isOutsideBuildHeight(this.getY());
            }
            // Paper end - Perf: Optimize isInWorldBounds
        """);
    }
}
