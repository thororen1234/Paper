package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneWire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Set", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.insert("before BlockRedstoneWire/a(World, BlockPosition, BlockPosition, IBlockData)/use i", """
                // CraftBukkit start
                if (i != j) {
                    BlockRedstoneEvent event = new BlockRedstoneEvent(world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), i, j);
                    world.getServer().getPluginManager().callEvent(event);

                    j = event.getNewCurrent();
                }
                // CraftBukkit end

        """);
        source.insert("before BlockRedstoneWire/a(World, BlockPosition, BlockPosition, IBlockData)/array_type", """
                    // PaperSpigot start - Fix cannons
                    if (world.paperSpigotConfig.fixCannons) {
                        this.R.add(blockposition.shift(EnumDirection.WEST));
                        this.R.add(blockposition.shift(EnumDirection.EAST));
                        this.R.add(blockposition.shift(EnumDirection.DOWN));
                        this.R.add(blockposition.shift(EnumDirection.UP));
                        this.R.add(blockposition.shift(EnumDirection.NORTH));
                        this.R.add(blockposition.shift(EnumDirection.SOUTH));
                        return iblockdata;
                    }
                    // PaperSpigot end
        """);
        source.insert("before BlockRedstoneWire/e(World, BlockPosition)/array_type", """
                    // PaperSpigot start - Fix cannons
                    if (world.paperSpigotConfig.fixCannons) {
                        world.applyPhysics(blockposition.shift(EnumDirection.WEST), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.EAST), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.NORTH), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.SOUTH), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.DOWN), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.UP), this);
                        return;
                    }
                    // PaperSpigot end
        """);
    }
}
