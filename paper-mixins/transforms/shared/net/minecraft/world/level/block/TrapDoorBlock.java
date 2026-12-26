package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TrapDoorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TrapDoorBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call getValue [2/3]", """
                        // Paper start - Call BlockRedstoneEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, signal)) {
                            return;
                        }
                        // Paper end - Call BlockRedstoneEvent
                        // Paper start - break redstone on trapdoors early
                        boolean open = state.getValue(TrapDoorBlock.OPEN) != signal;
                        // note: this must run before any state for this block/its neighbours are written to the world
                        // we allow the redstone event to fire so that plugins can block
                        if (signal && open) { // if we are now powered and it caused the trap door to open
                            // in this case, first check for the redstone on top first
                            BlockPos abovePos = pos.above();
                            BlockState above = level.getBlockState(abovePos);
                            if (above.getBlock() instanceof RedstoneWireBlock) {
                                level.setBlock(abovePos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_NEIGHBORS);
                                Block.popResource(level, abovePos, new ItemStack(net.minecraft.world.item.Items.REDSTONE));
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
