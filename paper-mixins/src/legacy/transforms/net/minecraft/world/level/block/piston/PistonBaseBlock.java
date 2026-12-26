package io.papermc.paper.transforms.net.minecraft.world.level.block.piston;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PistonBaseBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PistonBaseBlock/checkIfExtend(Level, BlockPos, BlockState)/access isSticky", "after PistonBaseBlock/checkIfExtend(Level, BlockPos, BlockState)/if [7/8]", """
                    // if (!this.isSticky) { // Paper - Fix sticky pistons and BlockPistonRetractEvent; Move further down
                    //     org.bukkit.block.Block block = world.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ());
                    //     BlockPistonRetractEvent event = new BlockPistonRetractEvent(block, ImmutableList.<org.bukkit.block.Block>of(), CraftBlock.notchToBlockFace(enumdirection));
                    //     world.getCraftServer().getPluginManager().callEvent(event);
                    //
                    //     if (event.isCancelled()) {
                    //         return;
                    //     }
                    // }
        """);
        source.insert("before PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/iblockdata1", """
                // Paper start - Protect Bedrock and End Portal/Frames from being destroyed; prevent retracting when we're facing the wrong way (we were replaced before retraction could occur)
                Direction directionQueuedAs = Direction.from3DDataValue(data & 7); // Paper - copied from below
                if (!io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits && enumdirection != directionQueuedAs) {
                    return false;
                }
                // Paper end - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/use pos [8/17]",
            //?} else {
            /*"before PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/int_literal [7/11]",
            *///?}
            """
                    // Paper start - Fix sticky pistons and BlockPistonRetractEvent; Move empty piston retract call to fix multiple event fires
                    if (!this.isSticky) {
                        if (!new BlockPistonRetractEvent(CraftBlock.at(world, pos), java.util.Collections.emptyList(), CraftBlock.notchToBlockFace(enumdirection)).callEvent()) {
                            return false;
                        }
                    }
                    // Paper end - Fix sticky pistons and BlockPistonRetractEvent
        """);
        source.replace("PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/and", """
                    world.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(pos, iblockdata2, (BlockState) this.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.from3DDataValue(data & 7)), enumdirection, false, true)); // Paper - Protect Bedrock and End Portal/Frames from being destroyed; diff on change
        """);
        source.insert("head PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/block [15/16]", """
                                // Paper start - Fix sticky pistons and BlockPistonRetractEvent; fire BlockPistonRetractEvent for sticky pistons retracting nothing (air)
                                if (type == TRIGGER_CONTRACT && iblockdata2.isAir()) {
                                    if (!new BlockPistonRetractEvent(CraftBlock.at(world, pos), java.util.Collections.emptyList(), CraftBlock.notchToBlockFace(enumdirection)).callEvent()) {
                                        return false;
                                    }
                                }
                                // Paper end - Fix sticky pistons and BlockPistonRetractEvent
        """);
        source.replace(
            //? if >= 1.21.3 {
            "head PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/block [16/16]", "tail PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/block [16/16]",
            //?} else {
            /*"after PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/block [9/16]", "tail PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/block [16/16]",
            *///?}
            """
                        // Paper start - Protect Bedrock and End Portal/Frames from being destroyed; fix headless pistons breaking blocks
                        BlockPos headPos = pos.relative(enumdirection);
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits || world.getBlockState(headPos) == Blocks.PISTON_HEAD.defaultBlockState().setValue(FACING, enumdirection)) { // double check to make sure we're not a headless piston.
                            world.removeBlock(headPos, false);
                        } else {
                            ((ServerLevel) world).getChunkSource().blockChanged(headPos); // ... fix client desync
                        }
                        // Paper end - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.replace(
            //? if >= 1.21.3 {
            "PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/use tileentity",
            //?} else {
            /*"PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/call dropResources",
            *///?}
            """
                        dropResources(iblockdata1, world, blockposition3, tileentity, pos); // Paper - Add BlockBreakBlockEvent
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/use j [4/5]", "after PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/use world [16/29]",
            //?} else {
            /*"after PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/minus [2/4]", "after PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/assignment [10/20]",
            *///?}
            """
                        // Paper start - fix a variety of piston desync dupes
                        boolean allowDesync = io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPistonDuplication;
                        BlockPos oldPos = blockposition3 = (BlockPos) list.get(j);
                        iblockdata1 = allowDesync ? world.getBlockState(oldPos) : null;
                        // Paper end - fix a variety of piston desync dupes
        """);
        //? if >= 1.21.3 {
        source.replace("PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/use j [5/5]", """
                        // Paper start - fix a variety of piston desync dupes
                        if (!allowDesync) {
                            iblockdata1 = world.getBlockState(oldPos);
                            map.replace(oldPos, iblockdata1);
                        }
                        world.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(blockposition3, iblockdata2, allowDesync ? (BlockState) list1.get(j) : iblockdata1, dir, extend, false));
                        if (!allowDesync) {
                            world.setBlock(oldPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_MOVE_BY_PISTON | 1024); // set air to prevent later physics updates from seeing this block
                        }
                        // Paper end - fix a variety of piston desync dupes
        """);
        //?} else {
        /*source.replace("PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/call get [3/5]", """
                        // Paper start - fix a variety of piston desync dupes
                        if (!allowDesync) {
                            iblockdata1 = world.getBlockState(oldPos);
                            map.replace(oldPos, iblockdata1);
                        }
                        world.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(blockposition3, iblockdata2, allowDesync ? list1.get(j) : iblockdata1, dir, retract, false));
                        if (!allowDesync) {
                            world.setBlock(oldPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_MOVE_BY_PISTON | 1024); // set air to prevent later physics updates from seeing this block
                        }
                        // Paper end - fix a variety of piston desync dupes
        """);
        *///?}
    }
}
