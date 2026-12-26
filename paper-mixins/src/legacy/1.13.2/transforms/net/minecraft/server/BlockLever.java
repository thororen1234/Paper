package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockLever implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.14.4 {
            "before BlockLever/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/int_literal",
            //?} else {
            /*"before BlockLever/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/int_literal",
            *///?}
            """
                    // CraftBukkit start - Interact Lever
                    boolean powered = !flag; // Old powered state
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
