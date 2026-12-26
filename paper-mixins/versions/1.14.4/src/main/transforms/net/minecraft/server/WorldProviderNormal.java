package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldProviderNormal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldProviderNormal/getDimensionManager()", """
            // CraftBukkit start
            /*
        """);
        source.insert("after WorldProviderNormal/getDimensionManager()", """
            */
            // CraftBukkit end
        """);
    }
}
