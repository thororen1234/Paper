package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneWire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.insert("after BlockRedstoneWire/a(World, BlockPosition, BlockPosition, IBlockData)/if [7/9]", """

                // CraftBukkit start
                if (i != j) {
                    BlockRedstoneEvent event = new BlockRedstoneEvent(world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), i, j);
                    world.getServer().getPluginManager().callEvent(event);

                    j = event.getNewCurrent();
                }
                // CraftBukkit end
        """);
    }
}
