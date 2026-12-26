package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDispenser implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockDispenser/d", """
            public static boolean eventFired = false; // CraftBukkit
        """);
        source.insert("before BlockDispenser/onPlace(World, BlockPosition, IBlockData)", """
            // Paper start - Removed override of onPlace that was reversing placement direction when
            // adjacent to another block, which was not consistent with single player block placement
            /*
        """);
        source.insert("after BlockDispenser/e(World, BlockPosition, IBlockData)", """
            */
            // Paper end
        """);
        source.insert(
            //? if >= 1.11.2 {
            "before BlockDispenser/dispense(World, BlockPosition)/call setItem",
            //?} else {
            /*"after BlockDispenser/dispense(World, BlockPosition)/itemstack1",
            *///?}
            """
                            eventFired = false; // CraftBukkit - reset event status
        """);
    }
}
