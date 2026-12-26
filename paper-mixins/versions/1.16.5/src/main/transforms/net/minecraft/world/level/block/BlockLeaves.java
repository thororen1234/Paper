package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockLeaves implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapes", """

        import org.bukkit.event.block.LeavesDecayEvent; // CraftBukkit
        """);
        source.insert("before BlockLeaves/tick(IBlockData, WorldServer, BlockPosition, Random)/call c", """
                    // CraftBukkit start
                    LeavesDecayEvent event = new LeavesDecayEvent(worldserver.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                    worldserver.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled() || worldserver.getType(blockposition).getBlock() != this) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
