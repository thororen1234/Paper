package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneLamp implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.14.4 {
            "before BlockRedstoneLamp/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition, boolean)/call setTypeAndData",
            //?} else {
            /*"before BlockRedstoneLamp/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition)/call setTypeAndData",
            *///?}
            """
                            // CraftBukkit start
                            if (CraftEventFactory.callRedstoneChange(world, blockposition, 0, 15).getNewCurrent() != 15) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.14.4 {
            "before BlockRedstoneLamp/tick(IBlockData, World, BlockPosition, Random)/call a",
            //?} else {
            /*"before BlockRedstoneLamp/a(IBlockData, World, BlockPosition, Random)/call a",
            *///?}
            """
                        // CraftBukkit start
                        if (CraftEventFactory.callRedstoneChange(world, blockposition, 15, 0).getNewCurrent() != 0) {
                            return;
                        }
                        // CraftBukkit end
        """);
    }
}
