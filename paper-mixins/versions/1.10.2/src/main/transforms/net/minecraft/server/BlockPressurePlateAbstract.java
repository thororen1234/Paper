package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPressurePlateAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.insert("before BlockPressurePlateAbstract/a(World, BlockPosition, IBlockData, int)/not_equal_to", """
                // CraftBukkit start - Interact Pressure Plate
                org.bukkit.World bworld = world.getWorld();
                org.bukkit.plugin.PluginManager manager = world.getServer().getPluginManager();

                if (flag != flag1) {
                    BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), i, j);
                    manager.callEvent(eventRedstone);

                    flag1 = eventRedstone.getNewCurrent() > 0;
                    j = eventRedstone.getNewCurrent();
                }
                // CraftBukkit end

        """);
    }
}
