package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPiston implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        // CraftBukkit start
        import java.util.AbstractList;
        import java.util.Collection;
        import java.util.Iterator;
        import java.util.ListIterator;

        import com.google.common.collect.ImmutableList;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.event.block.BlockPistonRetractEvent;
        import org.bukkit.event.block.BlockPistonExtendEvent;
        // CraftBukkit end
        """);
        source.insert("before BlockPiston/e(World, BlockPosition, IBlockData)/call set", """
                    // CraftBukkit start
                    if (!this.sticky) {
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        BlockPistonRetractEvent event = new BlockPistonRetractEvent(block, ImmutableList.<org.bukkit.block.Block>of(), CraftBlock.notchToBlockFace(enumdirection));
                        world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("BlockPiston/a(World, BlockPosition, IBlockData, int, int)/call k", """
                        if (!flag1 && a(block, world, blockposition1, enumdirection.opposite(), false) && (block.k() == 0 || block == Blocks.PISTON || block == Blocks.STICKY_PISTON)) { // CraftBukkit - remove 'block.getMaterial() != Material.AIR' condition
        """);
        source.insert("before BlockPiston/a(World, BlockPosition, EnumDirection, boolean)/i", """
                    // CraftBukkit start
                    final org.bukkit.block.Block bblock = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                    final List<BlockPosition> moved = pistonextendschecker.getMovedBlocks();
                    final List<BlockPosition> broken = pistonextendschecker.getBrokenBlocks();

                    List<org.bukkit.block.Block> blocks = new AbstractList<org.bukkit.block.Block>() {

                        @Override
                        public int size() {
                            return moved.size() + broken.size();
                        }

                        @Override
                        public org.bukkit.block.Block get(int index) {
                            if (index >= size() || index < 0) {
                                throw new ArrayIndexOutOfBoundsException(index);
                            }
                            BlockPosition pos = (BlockPosition) (index < moved.size() ? moved.get(index) : broken.get(index - moved.size()));
                            return bblock.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ());
                        }
                    };

        """);
        source.insert("after BlockPiston/a(World, BlockPosition, EnumDirection, boolean)/call opposite", """

                    org.bukkit.event.block.BlockPistonEvent event;
                    if (flag) {
                        event = new BlockPistonExtendEvent(bblock, blocks, CraftBlock.notchToBlockFace(enumdirection1));
                    } else {
                        event = new BlockPistonRetractEvent(bblock, blocks, CraftBlock.notchToBlockFace(enumdirection1));
                    }
                    world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        for (BlockPosition b : broken) {
                            world.notify(b);
                        }
                        for (BlockPosition b : moved) {
                            world.notify(b);
                            world.notify(b.shift(enumdirection1));
                        }
                        return false;
                    }
                    // CraftBukkit end
        """);
    }
}
