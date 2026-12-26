package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPlant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.9.4 {
            "after use javax",
            //?} else {
            /*"after use java",
            *///?}
            """
        // CraftBukkit start
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.event.block.BlockPhysicsEvent;
        // CraftBukkit end
        """);
        source.insert("after BlockPlant/e(World, BlockPosition, IBlockData)/call f", """
                    // CraftBukkit Start
                    org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    BlockPhysicsEvent event = new BlockPhysicsEvent(block, block.getTypeId());
                    world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
