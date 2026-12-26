package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldProviderTheEnd implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldProviderTheEnd/a(long, float)/i", "tail WorldProviderTheEnd/a(long, float)", """
                return 0.5F; // Paper - fix MC-93764
        """);
        source.insert("before WorldProviderTheEnd/getDimensionManager()", """
            // CraftBukkit start
            /*
        """);
        source.insert("after WorldProviderTheEnd/getDimensionManager()", """
            */
            // CraftBukkit end
        """);
    }
}
