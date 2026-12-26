package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDoor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.replace("BlockDoor/a(IBlockData, World, BlockPosition, Block, BlockPosition)/flag1", "");
        source.replace(
            //? if >= 1.12.2 {
            "BlockDoor/a(IBlockData, World, BlockPosition, Block, BlockPosition)/call m",
            //?} else {
            /*"BlockDoor/a(IBlockData, World, BlockPosition, Block, BlockPosition)/call n",
            *///?}
            """
                        // CraftBukkit start
                        org.bukkit.World bworld = world.getWorld();
                        org.bukkit.block.Block bukkitBlock = bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        org.bukkit.block.Block blockTop = bworld.getBlockAt(blockposition3.getX(), blockposition3.getY(), blockposition3.getZ());

                        int power = bukkitBlock.getBlockPower();
                        int powerTop = blockTop.getBlockPower();
                        if (powerTop > power) power = powerTop;
                        int oldPower = (Boolean) iblockdata2.get(BlockDoor.POWERED) ? 15 : 0;

                        if (oldPower == 0 ^ power == 0) {
                            BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(bukkitBlock, oldPower, power);
                            world.getServer().getPluginManager().callEvent(eventRedstone);

                            boolean flag1 = eventRedstone.getNewCurrent() > 0;
                            // CraftBukkit end
        """);
    }
}
