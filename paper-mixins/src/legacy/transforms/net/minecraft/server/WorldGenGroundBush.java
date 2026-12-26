package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenGroundBush implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail WorldGenGroundBush/generate(World, Random, BlockPosition)/block [3/8]", """
                // CraftBukkit start - Return false if gen was unsuccessful
                } else {
                    return false;
        """);
        source.insert("after WorldGenGroundBush/generate(World, Random, BlockPosition)/if [1/3]", """
                // CraftBukkit end

        """);
    }
}
