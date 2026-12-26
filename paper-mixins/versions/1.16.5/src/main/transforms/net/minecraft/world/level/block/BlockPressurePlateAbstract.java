package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPressurePlateAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapeCollision", """

        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit
        """);
        source.insert("after BlockPressurePlateAbstract/a(IBlockData, World, BlockPosition, Entity)/world", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
        """);
        source.insert("after BlockPressurePlateAbstract/a(World, BlockPosition, IBlockData, int)/flag1", """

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
