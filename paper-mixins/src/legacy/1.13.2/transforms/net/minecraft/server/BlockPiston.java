package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPiston implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Set",
        //? if >= 1.14.4 {
            """

        // CraftBukkit start
        import com.google.common.collect.ImmutableList;
        import java.util.AbstractList;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.event.block.BlockPistonRetractEvent;
        import org.bukkit.event.block.BlockPistonExtendEvent;
        // CraftBukkit end
        """);
        //?} else {
        /*    """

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
        *///?}
        source.insert("before BlockPiston/a(World, BlockPosition, IBlockData)/call a [5/5]", """
                    // CraftBukkit start
                    //if (!this.sticky) { // Paper - Prevents empty sticky pistons from firing retract - history behind is odd
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        BlockPistonRetractEvent event = new BlockPistonRetractEvent(block, ImmutableList.<org.bukkit.block.Block>of(), CraftBlock.notchToBlockFace(enumdirection));
                        world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                    //} // Paper
                    // PAIL: checkME - what happened to setTypeAndData?
                    // CraftBukkit end
        """);
        source.insert("after BlockPiston/a(World, BlockPosition, EnumDirection, boolean)/set", """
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
                    org.bukkit.event.block.BlockPistonEvent event;
                    if (flag) {
                        event = new BlockPistonExtendEvent(bblock, blocks, CraftBlock.notchToBlockFace(enumdirection1));
                    } else {
                        event = new BlockPistonRetractEvent(bblock, blocks, CraftBlock.notchToBlockFace(enumdirection1));
                    }
                    world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        for (BlockPosition b : broken) {
                            world.notify(b, Blocks.AIR.getBlockData(), world.getType(b), 3);
                        }
                        for (BlockPosition b : moved) {
                            world.notify(b, Blocks.AIR.getBlockData(), world.getType(b), 3);
                            b = b.shift(enumdirection1);
                            world.notify(b, Blocks.AIR.getBlockData(), world.getType(b), 3);
                        }
                        return false;
                    }
                    // CraftBukkit end
        """);
    }
}
