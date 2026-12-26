package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.replace("before BlockCommand/doPhysics(World, BlockPosition, IBlockData, Block)/if [2/3]", "head BlockCommand/doPhysics(World, BlockPosition, IBlockData, Block)/block [3/4]", """
                    // CraftBukkit start
                    org.bukkit.block.Block bukkitBlock = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    int old = flag1 ? 15 : 0;
                    int current = flag ? 15 : 0;

                    BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(bukkitBlock, old, current);
                    world.getServer().getPluginManager().callEvent(eventRedstone);
                    // CraftBukkit end

                    if (eventRedstone.getNewCurrent() > 0 && !(eventRedstone.getOldCurrent() > 0)) { // CraftBukkit
        """);
        source.replace("after BlockCommand/doPhysics(World, BlockPosition, IBlockData, Block)/call a", "head BlockCommand/doPhysics(World, BlockPosition, IBlockData, Block)/block [4/4]", """
                    } else if (!(eventRedstone.getNewCurrent() > 0) && eventRedstone.getOldCurrent() > 0) { // CraftBukkit
        """);
    }
}
