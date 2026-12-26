package io.papermc.paper.transforms.net.minecraft.world.level.block.piston;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPiston implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapes", """

        // CraftBukkit start
        import com.google.common.collect.ImmutableList;
        import java.util.AbstractList;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.event.block.BlockPistonRetractEvent;
        import org.bukkit.event.block.BlockPistonExtendEvent;
        // CraftBukkit end
        """);
        source.insert("before BlockPiston/a(World, BlockPosition, IBlockData)/call c [2/2]", """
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
        source.insert("after BlockPiston/a(IBlockData, World, BlockPosition, int, int)/call get", """
                // Paper start - prevent retracting when we're facing the wrong way (we were replaced before retraction could occur)
                EnumDirection directionQueuedAs = EnumDirection.fromType1(j & 7); // Paper - copied from below
                if (!com.destroystokyo.paper.PaperConfig.allowBlockPermanentBreakingExploits && enumdirection != directionQueuedAs) {
                    return false;
                }
                // Paper end - prevent retracting when we're facing the wrong way
        """);
        source.replace("BlockPiston/a(IBlockData, World, BlockPosition, int, int)/and", """
                    world.setTileEntity(blockposition, BlockPistonMoving.a((IBlockData) this.getBlockData().set(BlockPiston.FACING, EnumDirection.fromType1(j & 7)), enumdirection, false, true)); // Paper - diff on change, j is facing direction - copy this above
        """);
        source.replace("after BlockPiston/a(IBlockData, World, BlockPosition, int, int)/block [9/16]", "tail BlockPiston/a(IBlockData, World, BlockPosition, int, int)/block [16/16]", """
                        // Paper start - fix headless pistons breaking blocks
                        BlockPosition headPos = blockposition.shift(enumdirection);
                        if (com.destroystokyo.paper.PaperConfig.allowBlockPermanentBreakingExploits || world.getType(headPos) == Blocks.PISTON_HEAD.getBlockData().set(FACING, enumdirection)) { // double check to make sure we're not a headless piston.
                            world.setAir(headPos, false);
                        } else {
                            ((WorldServer)world).getChunkProvider().flagDirty(headPos); // ... fix client desync
                        }
                        // Paper end - fix headless pistons breaking blocks
        """);
        source.insert("after BlockPiston/a(World, BlockPosition, EnumDirection, boolean)/j", """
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
        source.replace("head BlockPiston/a(World, BlockPosition, EnumDirection, boolean)/block [7/13]", "before BlockPiston/a(World, BlockPosition, EnumDirection, boolean)/use enumdirection1", """
                        // Paper start - fix a variety of piston desync dupes
                        boolean allowDesync = com.destroystokyo.paper.PaperConfig.allowPistonDuplication;
                        BlockPosition oldPos = blockposition3 = (BlockPosition) list.get(k);
                        iblockdata1 = allowDesync ? world.getType(oldPos) : null;
                        // Paper end - fix a variety of piston desync dupes
        """);
        source.replace("after BlockPiston/a(World, BlockPosition, EnumDirection, boolean)/use BlockPiston", "after BlockPiston/a(World, BlockPosition, EnumDirection, boolean)/call a [4/6]", """
                        // Paper start - fix a variety of piston desync dupes
                        if (!allowDesync) {
                            iblockdata1 = world.getType(oldPos);
                            map.replace(oldPos, iblockdata1);
                        }
                        world.setTileEntity(blockposition3, BlockPistonMoving.a(allowDesync ? list1.get(k) : iblockdata1, enumdirection, flag, false));
                        if (!allowDesync) {
                            world.setTypeAndData(oldPos, Blocks.AIR.getBlockData(), 2 | 4 | 16 | 1024); // set air to prevent later physics updates from seeing this block
                        }
                        // Paper end - fix a variety of piston desync dupes
        """);
    }
}
