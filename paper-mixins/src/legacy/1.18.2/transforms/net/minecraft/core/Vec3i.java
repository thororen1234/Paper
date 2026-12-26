package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Vec3i implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Vec3i/x", "after Vec3i/z", """
            protected int x; // Paper - protected
            protected int y; // Paper - protected
            protected int z; // Paper - protected
        """);
        //? if >= 1.19.4 {
        source.insert("before Vec3i/<init>(int, int, int)", """
            // Paper start
            public final boolean isInsideBuildHeightAndWorldBoundsHorizontal(net.minecraft.world.level.LevelHeightAccessor levelHeightAccessor) {
                return getX() >= -30000000 && getZ() >= -30000000 && getX() < 30000000 && getZ() < 30000000 && !levelHeightAccessor.isOutsideBuildHeight(getY());
            }
            // Paper end

        """);
        //?} else {
        /*source.insert("after Vec3i/offsetCodec(int)", """

            // Paper start
            public final boolean isInsideBuildHeightAndWorldBoundsHorizontal(net.minecraft.world.level.LevelHeightAccessor levelHeightAccessor) {
                return getX() >= -30000000 && getZ() >= -30000000 && getX() < 30000000 && getZ() < 30000000 && !levelHeightAccessor.isOutsideBuildHeight(getY());
            }
            // Paper end
        """);
        *///?}
        source.replace("head Vec3i/equals(Object)", "after Vec3i/equals(Object)/object", """
            public final boolean equals(Object object) { // Paper
        """);
        source.replace("head Vec3i/hashCode()", "head Vec3i/hashCode()/block", """
            public final int hashCode() { // Paper
        """);
        source.replace("before Vec3i/getX()", "head Vec3i/getX()", """
            public final int getX() { // Paper
        """);
        source.replace("before Vec3i/getY()", "head Vec3i/getY()", """
            public final int getY() { // Paper
        """);
        source.replace("before Vec3i/getZ()", "head Vec3i/getZ()", """
            public final int getZ() { // Paper
        """);
    }
}
