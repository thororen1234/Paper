package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMinecartDetector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.13.2 {
            "after BlockMinecartDetector/a(World, BlockPosition, IBlockData)/if [1/4]",
            //?} else {
            /*"after BlockMinecartDetector/e(World, BlockPosition, IBlockData)/if [1/4]",
            *///?}
            """

                // CraftBukkit start
                if (flag != flag1) {
                    org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                    BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(block, flag ? 15 : 0, flag1 ? 15 : 0);
                    world.getServer().getPluginManager().callEvent(eventRedstone);

                    flag1 = eventRedstone.getNewCurrent() > 0;
                }
                // CraftBukkit end
        """);
    }
}
