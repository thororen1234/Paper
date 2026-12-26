package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockLever implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.11.2 {
            "before BlockLever/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/assignment",
            //?} else {
            /*"before BlockLever/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/assignment",
            *///?}
            """
                    // CraftBukkit start - Interact Lever
                    boolean powered = iblockdata.get(POWERED);
                    org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    int old = (powered) ? 15 : 0;
                    int current = (!powered) ? 15 : 0;

                    BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(block, old, current);
                    world.getServer().getPluginManager().callEvent(eventRedstone);

                    if ((eventRedstone.getNewCurrent() > 0) != (!powered)) {
                        return true;
                    }
                    // CraftBukkit end

        """);
    }
}
