package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldProviderHell implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldProviderHell/getWorldBorder()/anonymous/getCenterX()/block", "tail WorldProviderHell/getWorldBorder()/anonymous/getCenterX()", """
                        return super.getCenterX(); // CraftBukkit
        """);
        source.replace("head WorldProviderHell/getWorldBorder()/anonymous/getCenterZ()/block", "tail WorldProviderHell/getWorldBorder()/anonymous/getCenterZ()", """
                        return super.getCenterZ(); // CraftBukkit
        """);
        source.insert("before WorldProviderHell/getDimensionManager()", """
            // CraftBukkit start
            /*
        """);
        source.insert("tail WorldProviderHell", """
            */
            // CraftBukkit end
        """);
    }
}
