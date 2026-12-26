package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.13.2 {
            "after BlockCommand/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition)/flag1",
            //?} else {
            /*"after BlockCommand/a(IBlockData, World, BlockPosition, Block, BlockPosition)/flag1",
            *///?}
            """
                        // CraftBukkit start
                        org.bukkit.block.Block bukkitBlock = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        int old = flag1 ? 15 : 0;
                        int current = flag ? 15 : 0;

                        BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(bukkitBlock, old, current);
                        world.getServer().getPluginManager().callEvent(eventRedstone);
                        flag = eventRedstone.getNewCurrent() > 0;
                        // CraftBukkit end
        """);
    }
}
