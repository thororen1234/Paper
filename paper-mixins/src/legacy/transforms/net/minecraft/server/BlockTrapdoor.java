package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTrapdoor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.12.2 {
            "after BlockTrapdoor/a(IBlockData, World, BlockPosition, Block, BlockPosition)/call m",
            //?} else if >= 1.11.2 {
            /*"after BlockTrapdoor/a(IBlockData, World, BlockPosition, Block, BlockPosition)/call n",
            *///?} else {
            /*"after BlockTrapdoor/a(IBlockData, World, BlockPosition, Block)/call m",
            *///?}
            """
                        // CraftBukkit start
                        org.bukkit.World bworld = world.getWorld();
                        org.bukkit.block.Block bblock = bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                        int power = bblock.getBlockPower();
                        int oldPower = (Boolean) iblockdata.get(OPEN) ? 15 : 0;

                        if (oldPower == 0 ^ power == 0 || block.getBlockData().n()) {
                            BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(bblock, oldPower, power);
                            world.getServer().getPluginManager().callEvent(eventRedstone);
                            flag = eventRedstone.getNewCurrent() > 0;
                        }
                        // CraftBukkit end
        """);
    }
}
