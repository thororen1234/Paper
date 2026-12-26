package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTrapdoor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapeCollision", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.insert("before BlockTrapdoor/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition, boolean)/if [3/4]", """
                        // CraftBukkit start
                        org.bukkit.World bworld = world.getWorld();
                        org.bukkit.block.Block bblock = bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                        int power = bblock.getBlockPower();
                        int oldPower = (Boolean) iblockdata.get(OPEN) ? 15 : 0;

                        if (oldPower == 0 ^ power == 0 || block.getBlockData().isPowerSource()) {
                            BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(bblock, oldPower, power);
                            world.getServer().getPluginManager().callEvent(eventRedstone);
                            flag1 = eventRedstone.getNewCurrent() > 0;
                        }
                        // CraftBukkit end
        """);
    }
}
