package io.papermc.paper.transforms.net.minecraft.world.level.block.piston;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PistonBaseBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PistonBaseBlock/checkIfExtend(Level, BlockPos, BlockState)/use i [2/2]", """
                    // CraftBukkit start
                    // if (!this.isSticky) { // Paper - Fix sticky pistons and BlockPistonRetractEvent; Move further down
                    //     org.bukkit.block.Block block = world.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ());
                    //     BlockPistonRetractEvent event = new BlockPistonRetractEvent(block, ImmutableList.<org.bukkit.block.Block>of(), CraftBlock.notchToBlockFace(enumdirection));
                    //     world.getCraftServer().getPluginManager().callEvent(event);
                    //
                    //     if (event.isCancelled()) {
                    //         return;
                    //     }
                    // }
                    // PAIL: checkME - what happened to setTypeAndData?
                    // CraftBukkit end
        """);
        source.insert("before PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/blockState", """
                // Paper start - Protect Bedrock and End Portal/Frames from being destroyed; prevent retracting when we're facing the wrong way (we were replaced before retraction could occur)
                Direction directionQueuedAs = Direction.from3DDataValue(param & 7); // Paper - copied from below
                if (!io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits && direction != directionQueuedAs) {
                    return false;
                }
                // Paper end - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.insert("after PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/access TYPE", """
                    // Paper start - Fix sticky pistons and BlockPistonRetractEvent; Move empty piston retract call to fix multiple event fires
                    if (!this.isSticky) {
                        if (!new org.bukkit.event.block.BlockPistonRetractEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), java.util.Collections.emptyList(), org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(direction)).callEvent()) {
                            return false;
                        }
                    }
                    // Paper end - Fix sticky pistons and BlockPistonRetractEvent
        """);
        source.replace("PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/and", """
                            pos, blockState1, this.defaultBlockState().setValue(FACING, Direction.from3DDataValue(param & 7)), direction, false, true // Paper - Protect Bedrock and End Portal/Frames from being destroyed; diff on change
        """);
        source.insert("after PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/access STICKY_PISTON", """
                                // Paper start - Fix sticky pistons and BlockPistonRetractEvent; fire BlockPistonRetractEvent for sticky pistons retracting nothing (air)
                                if (id == TRIGGER_CONTRACT && blockState1.isAir()) {
                                    if (!new org.bukkit.event.block.BlockPistonRetractEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), java.util.Collections.emptyList(), org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(direction)).callEvent()) {
                                        return false;
                                    }
                                }
                                // Paper end - Fix sticky pistons and BlockPistonRetractEvent
        """);
        source.replace("head PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/block [14/14]", "tail PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/block [14/14]", """
                        // Paper start - Protect Bedrock and End Portal/Frames from being destroyed; fix headless pistons breaking blocks
                        BlockPos headPos = pos.relative(direction);
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits || level.getBlockState(headPos) == Blocks.PISTON_HEAD.defaultBlockState().setValue(FACING, direction)) { // double check to make sure we're not a headless piston.
                            level.removeBlock(headPos, false);
                        } else {
                            ((ServerLevel) level).getChunkSource().blockChanged(headPos); // ... fix client desync
                        }
                        // Paper end - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.insert("after PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/i", """
                    // CraftBukkit start
                    final org.bukkit.block.Block bblock = level.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ());

                    final List<BlockPos> moved = pistonStructureResolver.getToPush();
                    final List<BlockPos> broken = pistonStructureResolver.getToDestroy();

                    List<org.bukkit.block.Block> blocks = new java.util.AbstractList<>() {

                        @Override
                        public int size() {
                            return moved.size() + broken.size();
                        }

                        @Override
                        public org.bukkit.block.Block get(int index) {
                            if (index >= this.size() || index < 0) {
                                throw new ArrayIndexOutOfBoundsException(index);
                            }
                            BlockPos pos = index < moved.size() ? moved.get(index) : broken.get(index - moved.size());
                            return bblock.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ());
                        }
                    };
                    org.bukkit.event.block.BlockPistonEvent event;
                    if (extending) {
                        event = new org.bukkit.event.block.BlockPistonExtendEvent(bblock, blocks, org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(direction));
                    } else {
                        event = new org.bukkit.event.block.BlockPistonRetractEvent(bblock, blocks, org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(direction));
                    }
                    level.getCraftServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        for (BlockPos b : broken) {
                            level.sendBlockUpdated(b, Blocks.AIR.defaultBlockState(), level.getBlockState(b), 3);
                        }
                        for (BlockPos b : moved) {
                            level.sendBlockUpdated(b, Blocks.AIR.defaultBlockState(), level.getBlockState(b), 3);
                            b = b.relative(direction);
                            level.sendBlockUpdated(b, Blocks.AIR.defaultBlockState(), level.getBlockState(b), 3);
                        }
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.replace("PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/use blockEntity", """
                        dropResources(blockState1, level, blockPos2, blockEntity, pos); // Paper - Add BlockBreakBlockEvent
        """);
        source.replace("head PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/block [8/14]", "before PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/use direction", """
                        // Paper start - fix a variety of piston desync dupes
                        boolean allowDesync = io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPistonDuplication;
                        BlockPos blockPos2;
                        BlockPos oldPos = blockPos2 = toPush.get(i1);
                        BlockState blockState1 = allowDesync ? level.getBlockState(oldPos) : null;
                        // Paper end - fix a variety of piston desync dupes
        """);
        source.replace("PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/use i1 [5/5]", """
                        // Paper start - fix a variety of piston desync dupes
                        if (!allowDesync) {
                            blockState1 = level.getBlockState(oldPos);
                            map.replace(oldPos, blockState1);
                        }
                        level.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(blockPos2, blockState2, allowDesync ? list.get(i1) : blockState1, facing, extending, false));
                        if (!allowDesync) {
                            level.setBlock(oldPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_MOVE_BY_PISTON | 1024); // set air to prevent later physics updates from seeing this block
                        }
                        // Paper end - fix a variety of piston desync dupes
        """);
    }
}
