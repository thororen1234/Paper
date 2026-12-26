package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDoor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.replace("BlockDoor/a(IBlockData, World, BlockPosition, Block)/flag1", "");
        source.replace("BlockDoor/a(IBlockData, World, BlockPosition, Block)/call m", """
                        // CraftBukkit start
                        org.bukkit.World bworld = world.getWorld();
                        org.bukkit.block.Block bukkitBlock = bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        org.bukkit.block.Block blockTop = bworld.getBlockAt(blockposition2.getX(), blockposition2.getY(), blockposition2.getZ());

                        int power = bukkitBlock.getBlockPower();
                        int powerTop = blockTop.getBlockPower();
                        if (powerTop > power) power = powerTop;
                        int oldPower = (Boolean)iblockdata2.get(POWERED) ? 15 : 0;

                        if (oldPower == 0 ^ power == 0) {
                            BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(bukkitBlock, oldPower, power);
                            world.getServer().getPluginManager().callEvent(eventRedstone);

                            boolean flag1 = eventRedstone.getNewCurrent() > 0;
        """);
        source.insert("after BlockDoor/a(IBlockData, World, BlockPosition, Block)/if [8/9]", """
                        // CraftBukkit end
        """);
    }
}
