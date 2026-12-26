package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneLamp implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.9.4 {
            "after use javax",
            //?} else {
            /*"after use java",
            *///?}
            """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("before BlockRedstoneLamp/onPlace(World, BlockPosition, IBlockData)/access LIT_REDSTONE_LAMP", """
                        // CraftBukkit start
                        if (CraftEventFactory.callRedstoneChange(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), 0, 15).getNewCurrent() != 15) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.9.4 {
            "before BlockRedstoneLamp/a(IBlockData, World, BlockPosition, Block)/call getBlockData",
            //?} else {
            /*"before BlockRedstoneLamp/doPhysics(World, BlockPosition, IBlockData, Block)/call getBlockData",
            *///?}
            """
                        // CraftBukkit start
                        if (CraftEventFactory.callRedstoneChange(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), 0, 15).getNewCurrent() != 15) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("before BlockRedstoneLamp/b(World, BlockPosition, IBlockData, Random)/int_literal", """
                        // CraftBukkit start
                        if (CraftEventFactory.callRedstoneChange(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), 15, 0).getNewCurrent() != 0) {
                            return;
                        }
                        // CraftBukkit end
        """);
    }
}
