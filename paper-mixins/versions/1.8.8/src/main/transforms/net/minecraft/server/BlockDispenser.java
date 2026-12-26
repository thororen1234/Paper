package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDispenser implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockDispenser/O", """
            public static boolean eventFired = false; // CraftBukkit
        """);
        source.insert("after BlockDispenser/dispense(World, BlockPosition)/itemstack1", """
                            eventFired = false; // CraftBukkit - reset event status
        """);
    }
}
