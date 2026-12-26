package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDispenser implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockDispenser/block", "head BlockDispenser/block", """
            public static final Map<Item, IDispenseBehavior> REGISTRY = (Map) SystemUtils.a((new Object2ObjectOpenHashMap()), (object2objectopenhashmap) -> { // CraftBukkit - decompile error
        """);
        source.insert("after BlockDispenser/block", """
            public static boolean eventFired = false; // CraftBukkit
        """);
        source.insert("after BlockDispenser/dispense(World, BlockPosition)/not_equal_to", """
                        eventFired = false; // CraftBukkit - reset event status
        """);
    }
}
