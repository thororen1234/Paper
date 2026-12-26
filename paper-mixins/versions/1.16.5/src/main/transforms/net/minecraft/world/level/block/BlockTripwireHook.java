package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTripwireHook implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapeCollision", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.insert("before BlockTripwireHook/a(World, BlockPosition, IBlockData, boolean, boolean, int, IBlockData)/call a [6/7]", """
                // CraftBukkit start
                org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(block, 15, 0);
                world.getServer().getPluginManager().callEvent(eventRedstone);

                if (eventRedstone.getNewCurrent() > 0) {
                    return;
                }
                // CraftBukkit end

        """);
        source.insert("head BlockTripwireHook/a(World, BlockPosition, IBlockData, boolean, boolean, int, IBlockData)/block [10/15]", """
                    if (world.getType(blockposition).getBlock() == Blocks.TRIPWIRE_HOOK) // Paper - validate
        """);
    }
}
