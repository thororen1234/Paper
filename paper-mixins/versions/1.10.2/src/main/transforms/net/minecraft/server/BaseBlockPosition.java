package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseBlockPosition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BaseBlockPosition/c", """
            // Paper start
            public boolean isValidLocation() {
                return a >= -30000000 && c >= -30000000 && a < 30000000 && c < 30000000 && b >= 0 && b < 256;
            }
            public boolean isInvalidYLocation() {
                return b < 0 || b >= 256;
            }
            // Paper end
        """);
        source.replace("before BaseBlockPosition/compareTo(Object)", "head BaseBlockPosition/compareTo(Object)", """
            public int compareTo(BaseBlockPosition object) { // Paper - decompile fix
        """);
    }
}
