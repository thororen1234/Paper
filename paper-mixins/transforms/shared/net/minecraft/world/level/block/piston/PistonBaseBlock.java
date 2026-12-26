package io.papermc.paper.transforms.net.minecraft.world.level.block.piston;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PistonBaseBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/extendedState", """
                // Paper start - Protect Bedrock and End Portal/Frames from being destroyed; prevent retracting when we're facing the wrong way (we were replaced before retraction could occur)
                Direction directionQueuedAs = Direction.from3DDataValue(b1 & 7); // Paper - copied from below
                if (!io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits && direction != directionQueuedAs) {
                    return false;
                }
                // Paper end - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.insert("before PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/access UPDATE_NONE", """
                    // Paper start - Fix sticky pistons and BlockPistonRetractEvent; Move empty piston retract call to fix multiple event fires
                    if (!this.isSticky) {
                        if (!new org.bukkit.event.block.BlockPistonRetractEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), java.util.Collections.emptyList(), org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(direction)).callEvent()) {
                            return false;
                        }
                    }
                    // Paper end - Fix sticky pistons and BlockPistonRetractEvent
        """);
        source.replace("PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/call from3DDataValue", """
                            pos, movingPistonState, this.defaultBlockState().setValue(FACING, Direction.from3DDataValue(b1 & 7)), direction, false, true // Paper - Protect Bedrock and End Portal/Frames from being destroyed; diff on change
        """);
        source.insert("after PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/access STICKY_PISTON", """
                                // Paper start - Fix sticky pistons and BlockPistonRetractEvent; fire BlockPistonRetractEvent for sticky pistons retracting nothing (air)
                                if (b0 == TRIGGER_CONTRACT && movingState.isAir()) {
                                    if (!new org.bukkit.event.block.BlockPistonRetractEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), java.util.Collections.emptyList(), org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(direction)).callEvent()) {
                                        return false;
                                    }
                                }
                                // Paper end - Fix sticky pistons and BlockPistonRetractEvent
        """);
        source.replace("PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/call relative [3/3]", """
                        // Paper start - Protect Bedrock and End Portal/Frames from being destroyed; fix headless pistons breaking blocks
                        BlockPos headPos = pos.relative(direction);
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits || level.getBlockState(headPos) == Blocks.PISTON_HEAD.defaultBlockState().setValue(FACING, direction)) { // double check to make sure we're not a headless piston
                            level.removeBlock(headPos, false);
                        } else {
                            ((ServerLevel) level).getChunkSource().blockChanged(headPos); // ... fix client desync
                        }
                        // Paper end - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.replace("PistonBaseBlock/isPushable(BlockState, Level, BlockPos, Direction, boolean, Direction)/call isWithinBounds", """
                if (pos.getY() < level.getMinY() || pos.getY() > level.getMaxY() || !level.getWorldBorder().isWithinBounds(pos) || !level.getWorldBorder().isWithinBounds(pos.relative(direction))) { // Paper - Fix piston world border check
        """);
        source.insert("after PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/updateIndex", """
                // CraftBukkit start
                final org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, pistonPos);

                final List<BlockPos> moved = resolver.getToPush();
                final List<BlockPos> broken = resolver.getToDestroy();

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
                        return org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                    }
                };

                final org.bukkit.event.block.BlockPistonEvent event;
                if (extending) {
                    event = new org.bukkit.event.block.BlockPistonExtendEvent(
                        bukkitBlock, blocks, org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(pushDirection)
                    );
                } else {
                    event = new org.bukkit.event.block.BlockPistonRetractEvent(
                        bukkitBlock, blocks, org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(pushDirection)
                    );
                }
                if (!event.callEvent()) {
                    for (BlockPos brokenPos : broken) {
                        level.sendBlockUpdated(brokenPos, Blocks.AIR.defaultBlockState(), level.getBlockState(brokenPos), Block.UPDATE_ALL);
                    }
                    for (BlockPos movedPos : moved) {
                        level.sendBlockUpdated(movedPos, Blocks.AIR.defaultBlockState(), level.getBlockState(movedPos), Block.UPDATE_ALL);
                        movedPos = movedPos.relative(pushDirection);
                        level.sendBlockUpdated(movedPos, Blocks.AIR.defaultBlockState(), level.getBlockState(movedPos), Block.UPDATE_ALL);
                    }
                    return false;
                }
                // CraftBukkit end
        """);
        source.replace("PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/call dropResources", """
                    dropResources(state, level, pos, blockEntity, pistonPos); // Paper - Add BlockBreakBlockEvent
        """);
        source.replace("before PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/call get [2/5]", "before PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/use pushDirection", """
                    // Paper start - fix a variety of piston desync dupes
                    boolean allowDesync = io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPistonDuplication;
                    BlockPos oldPos = toPush.get(i);
                    BlockPos pos = oldPos;
                    BlockState blockState = allowDesync ? level.getBlockState(oldPos) : null;
                    // Paper end - fix a variety of piston desync dupes
        """);
        source.replace("PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/call get [3/5]", """
                    // Paper start - fix a variety of piston desync dupes
                    if (!allowDesync) {
                        blockState = level.getBlockState(oldPos);
                        deleteAfterMove.replace(oldPos, blockState);
                    }
                    level.setBlockEntity(
                        MovingPistonBlock.newMovingBlockEntity(pos, actualState, allowDesync ? toPushShapes.get(i) : blockState, direction, extending, false)
                    );
                    if (!allowDesync) {
                        level.setBlock(oldPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_MOVE_BY_PISTON | Block.UPDATE_SKIP_ON_PLACE); // set air to prevent later physics updates from seeing this block
                    }
                    // Paper end - fix a variety of piston desync dupes
        """);
    }
}
