package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TrapDoorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TrapDoorBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/if [4/5]", "head TrapDoorBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/block [5/6]", """
                        boolean open = (Boolean) state.getValue(TrapDoorBlock.OPEN) != flag1; // Paper - break redstone on trapdoors early
                        // Paper start - break redstone on trapdoors early
                        // note: this must run before any state for this block/its neighborus are written to the world
                        // we allow the redstone event to fire so that plugins can block
                        if (flag1 && open) { // if we are now powered and it caused the trap door to open
                            // in this case, first check for the redstone on top first
                            BlockPos abovePos = pos.above();
                            BlockState above = world.getBlockState(abovePos);
                            if (above.getBlock() instanceof RedStoneWireBlock) {
                                world.setBlock(abovePos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_NEIGHBORS);
                                Block.popResource(world, abovePos, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.REDSTONE));
                                // now check that this didn't change our state
                                if (world.getBlockState(pos) != state) {
                                    // our state was changed, so we cannot propagate this update
                                    return;
                                }
                            }
                        }
                        // Paper end - break redstone on trapdoors early
                        if (open) { // Paper - break redstone on trapdoors early
        """);
    }
}
