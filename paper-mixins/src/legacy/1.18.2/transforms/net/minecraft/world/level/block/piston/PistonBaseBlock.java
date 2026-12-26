package io.papermc.paper.transforms.net.minecraft.world.level.block.piston;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PistonBaseBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PistonBaseBlock/checkIfExtend(Level, BlockPos, BlockState)/access isSticky", "after PistonBaseBlock/checkIfExtend(Level, BlockPos, BlockState)/if [7/8]", """
                    // if (!this.isSticky) { // Paper - Move further down
                    //     org.bukkit.block.Block block = world.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ());
                    //     BlockPistonRetractEvent event = new BlockPistonRetractEvent(block, ImmutableList.<org.bukkit.block.Block>of(), CraftBlock.notchToBlockFace(enumdirection));
                    //     world.getCraftServer().getPluginManager().callEvent(event);
                    //
                    //     if (event.isCancelled()) {
                    //         return;
                    //     }
                    // }
        """);
        source.insert("after PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/enumdirection",
        //? if >= 1.19.4 {
            """
                // Paper start - prevent retracting when we're facing the wrong way (we were replaced before retraction could occur)
                Direction directionQueuedAs = Direction.from3DDataValue(data & 7); // Paper - copied from below
                if (!io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits && enumdirection != directionQueuedAs) {
                    return false;
                }
                // Paper end - prevent retracting when we're facing the wrong way
        """);
        //?} else {
        /*    """
                // Paper start - prevent retracting when we're facing the wrong way (we were replaced before retraction could occur)
                Direction directionQueuedAs = Direction.from3DDataValue(data & 7); // Paper - copied from below
                if (!com.destroystokyo.paper.PaperConfig.allowBlockPermanentBreakingExploits && enumdirection != directionQueuedAs) {
                    return false;
                }
                // Paper end - prevent retracting when we're facing the wrong way
        """);
        *///?}
        source.insert("before PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/int_literal [7/11]", """
                    // Paper start - Move empty piston retract call to fix multiple event fires
                    if (!this.isSticky) {
                        if (!new BlockPistonRetractEvent(CraftBlock.at(world, pos), java.util.Collections.emptyList(), CraftBlock.notchToBlockFace(enumdirection)).callEvent()) {
                            return false;
                        }
                    }
                    // Paper end
        """);
        source.replace("PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/and", """
                    world.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(pos, iblockdata1, (BlockState) this.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.from3DDataValue(data & 7)), enumdirection, false, true)); // Paper - diff on change
        """);
        source.insert("head PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/block [15/16]", """
                                // Paper start - fire BlockPistonRetractEvent for sticky pistons retracting nothing (air)
                                if (type == TRIGGER_CONTRACT && iblockdata2.isAir()) {
                                    if (!new BlockPistonRetractEvent(CraftBlock.at(world, pos), java.util.Collections.emptyList(), CraftBlock.notchToBlockFace(enumdirection)).callEvent()) {
                                        return false;
                                    }
                                }
                                // Paper end
        """);
        source.replace("after PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/block [9/16]", "tail PistonBaseBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/block [16/16]",
        //? if >= 1.19.4 {
            """
                        // Paper start - fix headless pistons breaking blocks
                        BlockPos headPos = pos.relative(enumdirection);
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits || world.getBlockState(headPos) == Blocks.PISTON_HEAD.defaultBlockState().setValue(FACING, enumdirection)) { // double check to make sure we're not a headless piston.
                            world.removeBlock(headPos, false);
                        } else {
                            ((ServerLevel)world).getChunkSource().blockChanged(headPos); // ... fix client desync
                        }
                        // Paper end - fix headless pistons breaking blocks
        """);
        //?} else {
        /*    """
                        // Paper start - fix headless pistons breaking blocks
                        BlockPos headPos = pos.relative(enumdirection);
                        if (com.destroystokyo.paper.PaperConfig.allowBlockPermanentBreakingExploits || world.getBlockState(headPos) == Blocks.PISTON_HEAD.defaultBlockState().setValue(FACING, enumdirection)) { // double check to make sure we're not a headless piston.
                            world.removeBlock(headPos, false);
                        } else {
                            ((ServerLevel)world).getChunkSource().blockChanged(headPos); // ... fix client desync
                        }
                        // Paper end - fix headless pistons breaking blocks
        """);
        *///?}
        source.replace("PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/call dropResources", """
                        dropResources(iblockdata1, world, blockposition3, tileentity, pos); // Paper
        """);
        source.replace("after PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/minus [2/4]", "after PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/assignment [10/20]",
        //? if >= 1.19.4 {
            """
                        // Paper start - fix a variety of piston desync dupes
                        boolean allowDesync = io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPistonDuplication;
                        BlockPos oldPos = blockposition3 = (BlockPos) list.get(k);
                        iblockdata1 = allowDesync ? world.getBlockState(oldPos) : null;
                        // Paper end - fix a variety of piston desync dupes
        """);
        //?} else {
        /*    """
                        // Paper start - fix a variety of piston desync dupes
                        boolean allowDesync = com.destroystokyo.paper.PaperConfig.allowPistonDuplication;
                        BlockPos oldPos = blockposition3 = (BlockPos) list.get(k);
                        iblockdata1 = allowDesync ? world.getBlockState(oldPos) : null;
                        // Paper end - fix a variety of piston desync dupes
        """);
        *///?}
        source.replace("PistonBaseBlock/moveBlocks(Level, BlockPos, Direction, boolean)/call get [4/6]", """
                        // Paper start - fix a variety of piston desync dupes
                        if (!allowDesync) {
                            iblockdata1 = world.getBlockState(oldPos);
                            map.replace(oldPos, iblockdata1);
                        }
                        world.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(blockposition3, iblockdata2, allowDesync ? list1.get(k) : iblockdata1, dir, retract, false));
                        if (!allowDesync) {
                            world.setBlock(oldPos, Blocks.AIR.defaultBlockState(), 2 | 4 | 16 | 1024); // set air to prevent later physics updates from seeing this block
                        }
                        // Paper end - fix a variety of piston desync dupes
        """);
    }
}
