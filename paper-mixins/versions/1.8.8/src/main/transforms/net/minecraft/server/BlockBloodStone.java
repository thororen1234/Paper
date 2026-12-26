package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBloodStone implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.insert("tail BlockBloodStone", """

            // CraftBukkit start
            //@Override // PaperSpigot - Remove completely invalid Redstone event for Netherrack
            public void doPhysics_nvmplsdont(World world, BlockPosition position, IBlockData iblockdata, Block block) {
                if (block != null && block.isPowerSource()) {
                    org.bukkit.block.Block bl = world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ());
                    int power = bl.getBlockPower();

                    BlockRedstoneEvent event = new BlockRedstoneEvent(bl, power, power);
                    world.getServer().getPluginManager().callEvent(event);
                }
            }
            // CraftBukkit end
        """);
    }
}
