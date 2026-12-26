package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseBlockPosition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BaseBlockPosition/a", "after BaseBlockPosition/c", """
            // Paper start
            protected int x;
            protected int y;
            protected int z;

            public final boolean isValidLocation() {
                return x >= -30000000 && z >= -30000000 && x < 30000000 && z < 30000000 && y >= 0 && y < 256;
            }
            public final boolean isInvalidYLocation() {
                return y < 0 || y >= 256;
            }
            // Paper end
        """);
        source.replace("head BaseBlockPosition/<init>(int, int, int)", "tail BaseBlockPosition/<init>(int, int, int)", """
                this.x = i;
                this.y = j;
                this.z = k;
        """);
        source.replace("before BaseBlockPosition/equals(Object)", "head BaseBlockPosition/equals(Object)", """
            public final boolean equals(Object object) { // Paper
        """);
        source.replace("BaseBlockPosition/equals(Object)/call getX", """
                    return x == baseblockposition.x && z == baseblockposition.z && y == baseblockposition.y; // Paper
        """);
        source.replace("before BaseBlockPosition/hashCode()", "tail BaseBlockPosition/hashCode()", """
            public final int hashCode() { // Paper
                return (this.y + this.z * 31) * 31 + this.x; // Paper
        """);
        source.replace("before BaseBlockPosition/getX()", "tail BaseBlockPosition/getX()", """
            // Paper start
            public final int getX() {
                return this.x;
        """);
        source.replace("before BaseBlockPosition/getY()", "tail BaseBlockPosition/getY()", """
            public final int getY() {
                return this.y;
        """);
        source.replace("before BaseBlockPosition/getZ()", "tail BaseBlockPosition/getZ()", """
            public final int getZ() {
                return this.z;
        """);
        source.insert("after BaseBlockPosition/getZ()", """
            // Paper end
        """);
        source.insert("after BaseBlockPosition/shift(EnumDirection, int)", """
            // Paper end
        """);
        source.replace("head BaseBlockPosition/a(BaseBlockPosition, double)", "tail BaseBlockPosition/a(BaseBlockPosition, double)", """
                return this.distanceSquared((double) baseblockposition.x, (double) baseblockposition.y, (double) baseblockposition.z, false) < d0 * d0; // Paper
        """);
        source.insert("before BaseBlockPosition/m(BaseBlockPosition)", """
            public final double distanceSquared(BaseBlockPosition baseblockposition) { return m(baseblockposition); } // Paper - OBFHELPER
        """);
        source.replace("head BaseBlockPosition/n(BaseBlockPosition)", "after BaseBlockPosition/n(BaseBlockPosition)/f2", """
                float f = (float) Math.abs(baseblockposition.getX() - this.x); // Paper
                float f1 = (float) Math.abs(baseblockposition.getY() - this.y); // Paper
                float f2 = (float) Math.abs(baseblockposition.getZ() - this.z); // Paper
        """);
    }
}
