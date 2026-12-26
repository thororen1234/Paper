package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GeneratorAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail GeneratorAccess", """

            net.minecraft.server.level.WorldServer getMinecraftWorld(); // CraftBukkit
        """);
    }
}
