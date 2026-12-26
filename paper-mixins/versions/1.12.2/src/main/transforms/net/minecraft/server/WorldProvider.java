package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldProvider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldProvider/n()", """
            public final boolean isSkyMissing() { return this.n(); } // Paper - OBFHELPER
        """);
        source.replace("head WorldProvider/c(int, int)", "tail WorldProvider/c(int, int)", """
                return !this.b.shouldStayLoaded(i, j); // Paper - Use shouldStayLoaded check for all worlds
        """);
    }
}
