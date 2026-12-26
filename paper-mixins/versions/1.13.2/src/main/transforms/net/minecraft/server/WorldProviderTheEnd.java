package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldProviderTheEnd implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldProviderTheEnd/a(long, float)", "tail WorldProviderTheEnd/a(long, float)", """
                return 0.5F; // Paper - fix MC-93764
        """);
    }
}
