package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TrapDoorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TrapDoorBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/if [3/4]", "before TrapDoorBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/assignment", """
                        // if (state.getValue(OPEN) != hasNeighborSignal) {
                        // CraftBukkit start
                        org.bukkit.World bworld = level.getWorld();
                        org.bukkit.block.Block bblock = bworld.getBlockAt(pos.getX(), pos.getY(), pos.getZ());

                        int power = bblock.getBlockPower();
                        int oldPower = state.getValue(TrapDoorBlock.OPEN) ? 15 : 0;

                        if (oldPower == 0 ^ power == 0 || neighborBlock.defaultBlockState().isSignalSource()) {
                            org.bukkit.event.block.BlockRedstoneEvent eventRedstone = new org.bukkit.event.block.BlockRedstoneEvent(bblock, oldPower, power);
                            level.getCraftServer().getPluginManager().callEvent(eventRedstone);
                            hasNeighborSignal = eventRedstone.getNewCurrent() > 0;
                        }
                        // CraftBukkit end
                        // Paper start - break redstone on trapdoors early
                        boolean open = state.getValue(TrapDoorBlock.OPEN) != hasNeighborSignal;
                        // note: this must run before any state for this block/its neighborus are written to the world
                        // we allow the redstone event to fire so that plugins can block
                        if (hasNeighborSignal && open) { // if we are now powered and it caused the trap door to open
                            // in this case, first check for the redstone on top first
                            BlockPos abovePos = pos.above();
                            BlockState above = level.getBlockState(abovePos);
                            if (above.getBlock() instanceof RedStoneWireBlock) {
                                level.setBlock(abovePos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_NEIGHBORS);
                                Block.popResource(level, abovePos, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.REDSTONE));
                                // now check that this didn't change our state
                                if (level.getBlockState(pos) != state) {
                                    // our state was changed, so we cannot propagate this update
                                    return;
                                }
                            }
                        }
                        if (open) {
                        // Paper end - break redstone on trapdoors early
        """);
    }
}
