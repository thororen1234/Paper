package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldProvider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WorldProvider/c(int, int)", "tail WorldProvider/c(int, int)", """
            public boolean c(int i, int j) { // Method is "can chunk unload"
                return !this.b.shouldStayLoaded(i, j); // Paper - Use shouldStayLoaded check for all worlds
        """);
    }
}
