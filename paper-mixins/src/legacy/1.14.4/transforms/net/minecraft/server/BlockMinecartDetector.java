package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMinecartDetector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        //? if >= 1.15.2 {
        source.insert("head BlockMinecartDetector/a(World, BlockPosition, IBlockData)", """
                if (iblockdata.getBlock() != this) { return; } // Paper - not our block, don't do anything
        """);
        //?}
        source.insert("after BlockMinecartDetector/a(World, BlockPosition, IBlockData)/iblockdata1", """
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
