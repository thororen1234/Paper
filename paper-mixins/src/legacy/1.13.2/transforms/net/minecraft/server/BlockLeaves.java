package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockLeaves implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.14.4 {
            "after use java",
            //?} else {
            /*"after use javax",
            *///?}
            """

        import org.bukkit.event.block.LeavesDecayEvent; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.14.4 {
            "before BlockLeaves/c(IBlockData, World, BlockPosition, Random)/call c",
            //?} else {
            /*"before BlockLeaves/b(IBlockData, World, BlockPosition, Random)/call a",
            *///?}
            """
                    // CraftBukkit start
                    LeavesDecayEvent event = new LeavesDecayEvent(world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                    world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled() || world.getType(blockposition).getBlock() != this) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
