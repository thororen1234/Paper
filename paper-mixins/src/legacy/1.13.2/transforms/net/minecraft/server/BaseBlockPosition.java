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
            public boolean isValidLocation() {
                return x >= -30000000 && z >= -30000000 && x < 30000000 && z < 30000000 && y >= 0 && y < 256;
            }
            public boolean isInvalidYLocation() {
                return y < 0 || y >= 256;
            }
            // Paper end
        """);
        source.replace("head BaseBlockPosition/<init>(int, int, int)", "tail BaseBlockPosition/<init>(int, int, int)", """
                this.x = i;
                this.y = j;
                this.z = k;
        """);
        source.replace("before BaseBlockPosition/getX()", "tail BaseBlockPosition/getX()", """
            // Paper start
            public final int getX() {
                return this.x;
        """);
        source.replace("head BaseBlockPosition/getY()", "tail BaseBlockPosition/getY()", """
                return this.y;
        """);
        source.replace("head BaseBlockPosition/getZ()", "tail BaseBlockPosition/getZ()", """
                return this.z;
        """);
        source.insert("after BaseBlockPosition/getZ()", """
            // Paper end
        """);
        //? if >= 1.14.4 {
        source.replace("head BaseBlockPosition/a(BaseBlockPosition, double)", "tail BaseBlockPosition/a(BaseBlockPosition, double)", """
                return this.distanceSquared((double) baseblockposition.x, (double) baseblockposition.y, (double) baseblockposition.z, false) < d0 * d0; // Paper
        """);
        source.replace("head BaseBlockPosition/n(BaseBlockPosition)", "after BaseBlockPosition/n(BaseBlockPosition)/f2", """
                float f = (float) Math.abs(baseblockposition.getX() - this.x); // Paper
                float f1 = (float) Math.abs(baseblockposition.getY() - this.y); // Paper
                float f2 = (float) Math.abs(baseblockposition.getZ() - this.z); // Paper
        """);
        //?}
    }
}
