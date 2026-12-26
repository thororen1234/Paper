package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpongeBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)", "after SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/access breadthFirstTraversal", """
                org.bukkit.craftbukkit.util.BlockStateListPopulator blockList = new org.bukkit.craftbukkit.util.BlockStateListPopulator(level); // CraftBukkit - Use BlockStateListPopulator
                BlockPos.breadthFirstTraversal(
        """);
        source.replace("before SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/blockState", "after SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/fluidState", """
                                // CraftBukkit start
                                BlockState blockState = blockList.getBlockState(blockPos);
                                FluidState fluidState = blockList.getFluidState(blockPos);
                                // CraftBukkit end
        """);
        source.replace("SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/call isEmpty", """
                                    && !bucketPickup.pickupBlock(null, blockList, blockPos, blockState).isEmpty()) { // CraftBukkit
        """);
        source.replace("after SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/use LiquidBlock", "tail SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/block [10/12]", """
                                        blockList.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 3); // CraftBukkit
        """);
        source.replace("before SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/blockEntity", "tail SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/block [11/12]", """
                                        // CraftBukkit start
                                        // BlockEntity blockEntity = blockState.hasBlockEntity() ? level.getBlockEntity(blockPos) : null;
                                        // dropResources(blockState, level, blockPos, blockEntity);
                                        // level.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 3);
                                        blockList.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 3);
                                        // CraftBukkit end
        """);
        source.replace("after SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/block [4/12]", "tail SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)", """
                    );
                // CraftBukkit start
                java.util.List<org.bukkit.craftbukkit.block.CraftBlockState> blocks = blockList.getList(); // Is a clone
                if (!blocks.isEmpty()) {
                    final org.bukkit.block.Block sponge = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);

                    org.bukkit.event.block.SpongeAbsorbEvent event = new org.bukkit.event.block.SpongeAbsorbEvent(sponge, (java.util.List<org.bukkit.block.BlockState>) (java.util.List) blocks);
                    if (!event.callEvent()) {
                        return false;
                    }

                    for (org.bukkit.craftbukkit.block.CraftBlockState block : blocks) {
                        BlockPos blockPos = block.getPosition();
                        BlockState state = level.getBlockState(blockPos);
                        FluidState fluid = level.getFluidState(blockPos);

                        if (fluid.is(FluidTags.WATER)) {
                            if (state.getBlock() instanceof BucketPickup bucketPickup && !bucketPickup.pickupBlock(null, blockList, blockPos, state).isEmpty()) {
                                // NOP
                            } else if (state.getBlock() instanceof LiquidBlock) {
                                // NOP
                            } else if (state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT) || state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS)) {
                                BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(blockPos) : null;

                                // Paper start - Fix SpongeAbsortEvent handling
                                if (block.getHandle().isAir()) {
                                dropResources(state, level, blockPos, blockEntity);
                                }
                                // Paper end - Fix SpongeAbsortEvent handling
                            }
                        }
                        level.setBlock(blockPos, block.getHandle(), block.getFlag());
                    }

                    return true;
                }
                return false;
                // CraftBukkit end
        """);
    }
}
