package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBeacon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BlockBeacon/a(World, BlockPosition)", "before BlockBeacon/a(World, BlockPosition)/chunk", """
                // HttpUtilities.a.submit(() -> { // CraftBukkit - dangerously threaded
        """);
        source.replace("tail BlockBeacon/a(World, BlockPosition)/block [2/7]", "tail BlockBeacon/a(World, BlockPosition)", """
                // }); // CraftBukkit
        """);
    }
}
