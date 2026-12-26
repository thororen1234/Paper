package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseBlockPosition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BaseBlockPosition/a", "after BaseBlockPosition/e", """
            private int a;public final void setX(final int x) { this.a = x; } // Paper - OBFHELPER
            private int b;public final void setY(final int y) { this.b = y; } // Paper - OBFHELPER
            private int e;public final void setZ(final int z) { this.e = z; } // Paper - OBFHELPER

            // Paper start
            public boolean isValidLocation() {
                return getX() >= -30000000 && getZ() >= -30000000 && getX() < 30000000 && getZ() < 30000000 && getY() >= 0 && getY() < 256;
            }
            public boolean isInvalidYLocation() {
                return b < 0 || b >= 256;
            }
            // Paper end
        """);
        source.replace("before BaseBlockPosition/equals(Object)", "head BaseBlockPosition/equals(Object)", """
            public final boolean equals(Object object) { // Paper
        """);
        source.replace("before BaseBlockPosition/hashCode()", "head BaseBlockPosition/hashCode()", """
            public final int hashCode() { // Paper
        """);
        source.replace("before BaseBlockPosition/getX()", "head BaseBlockPosition/getX()", """
            public final int getX() { // Paper
        """);
        source.replace("before BaseBlockPosition/getY()", "head BaseBlockPosition/getY()", """
            public final int getY() { // Paper
        """);
        source.replace("before BaseBlockPosition/getZ()", "head BaseBlockPosition/getZ()", """
            public final int getZ() { // Paper
        """);
        source.replace("before BaseBlockPosition/o(int)", "head BaseBlockPosition/o(int)", """
            public void o(int i) { // Paper - protected -> public
        """);
        source.replace("before BaseBlockPosition/p(int)", "head BaseBlockPosition/p(int)", """
            public void p(int i) { // Paper - protected -> public
        """);
        source.replace("before BaseBlockPosition/q(int)", "head BaseBlockPosition/q(int)", """
            public void q(int i) { // Paper - protected -> public
        """);
        source.insert("before BaseBlockPosition/j(BaseBlockPosition)", """
            public final double distanceSquared(BaseBlockPosition baseblockposition) { return j(baseblockposition); } // Paper - OBFHELPER
        """);
    }
}
