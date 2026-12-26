package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDiodeAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.14.4 {
            "after BlockDiodeAbstract/tick(IBlockData, World, BlockPosition, Random)/conditional_and",
            //?} else {
            /*"after BlockDiodeAbstract/a(IBlockData, World, BlockPosition, Random)/conditional_and",
            *///?}
            """
                        // CraftBukkit start
                        if (CraftEventFactory.callRedstoneChange(world, blockposition, 15, 0).getNewCurrent() != 0) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.14.4 {
            "head BlockDiodeAbstract/tick(IBlockData, World, BlockPosition, Random)/block [4/5]",
            //?} else {
            /*"head BlockDiodeAbstract/a(IBlockData, World, BlockPosition, Random)/block [4/5]",
            *///?}
            """
                        // CraftBukkit start
                        if (CraftEventFactory.callRedstoneChange(world, blockposition, 0, 15).getNewCurrent() != 15) {
                            return;
                        }
                        // CraftBukkit end
        """);
    }
}
