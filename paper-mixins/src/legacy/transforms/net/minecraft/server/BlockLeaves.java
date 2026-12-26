package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockLeaves implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.9.4 {
            "after use javax",
            //?} else {
            /*"after use java",
            *///?}
            """

        import org.bukkit.event.block.LeavesDecayEvent; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.9.4 {
            "head BlockLeaves/b(World, BlockPosition)",
            //?} else {
            /*"head BlockLeaves/e(World, BlockPosition)",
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
