package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMinecartMobSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail EntityMinecartMobSpawner", """

            // CraftBukkit start
            public boolean bC() {
                return true;
            }
            // CraftBukkit end
        """);
    }
}
