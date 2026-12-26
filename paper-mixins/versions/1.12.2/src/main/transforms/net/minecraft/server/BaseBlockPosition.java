package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseBlockPosition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BaseBlockPosition/a", "after BaseBlockPosition/c", """
            // Paper start - Make mutable and protected for MutableBlockPos and PooledBlockPos
            protected int a;
            protected int b;
            protected int c;

            public final boolean isValidLocation() {
                return a >= -30000000 && c >= -30000000 && a < 30000000 && c < 30000000 && b >= 0 && b < 256;
            }
            public boolean isInvalidYLocation() {
                return b < 0 || b >= 256;
            }
            // Paper end
        """);
        source.replace("before BaseBlockPosition/getX()", "head BaseBlockPosition/getX()", """
            // Paper start - Only allow a single implementation
            public final int getX() {
        """);
        source.replace("before BaseBlockPosition/getY()", "head BaseBlockPosition/getY()", """
            public final int getY() {
        """);
        source.replace("before BaseBlockPosition/getZ()", "head BaseBlockPosition/getZ()", """
            public final int getZ() {
        """);
        source.insert("after BaseBlockPosition/getZ()", """
            // Paper end
        """);
        source.replace("before BaseBlockPosition/compareTo(Object)", "head BaseBlockPosition/compareTo(Object)", """
            public int compareTo(BaseBlockPosition object) { // Paper - decompile fix
        """);
    }
}
