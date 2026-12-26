package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockStationary implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.craftbukkit.event.CraftEventFactory;  // CraftBukkit
        """);
        source.insert(
            //? if >= 1.9.4 {
            "after BlockStationary/b(World, BlockPosition, IBlockData, Random)/call c",
            //?} else {
            /*"after BlockStationary/b(World, BlockPosition, IBlockData, Random)/call f",
            *///?}
            """
                                         // CraftBukkit start - Prevent lava putting something on fire
                                        if (world.getType(blockposition1) != Blocks.FIRE) {
                                            if (CraftEventFactory.callBlockIgniteEvent(world, blockposition1.getX(), blockposition1.getY(), blockposition1.getZ(), blockposition.getX(), blockposition.getY(), blockposition.getZ()).isCancelled()) {
                                                continue;
                                            }
                                        }
                                        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.9.4 {
            "after BlockStationary/b(World, BlockPosition, IBlockData, Random)/call d",
            //?} else {
            /*"after BlockStationary/b(World, BlockPosition, IBlockData, Random)/call m",
            *///?}
            """
                                    // CraftBukkit start - Prevent lava putting something on fire
                                    BlockPosition up = blockposition2.up();
                                    if (world.getType(up) != Blocks.FIRE) {
                                        if (CraftEventFactory.callBlockIgniteEvent(world, up.getX(), up.getY(), up.getZ(), blockposition.getX(), blockposition.getY(), blockposition.getZ()).isCancelled()) {
                                            continue;
                                        }
                                    }
                                    // CraftBukkit end
        """);
    }
}
