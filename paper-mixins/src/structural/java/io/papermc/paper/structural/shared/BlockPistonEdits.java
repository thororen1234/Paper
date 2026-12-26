package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class BlockPistonEdits {

    private BlockPistonEdits() {
    }

    public static void firePistonEvent(final Source source, final String location) {
        source.insert(location, """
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
