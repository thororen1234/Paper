package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpongeBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/consumer", """
                org.bukkit.craftbukkit.util.BlockStateListPopulator blockList = new org.bukkit.craftbukkit.util.BlockStateListPopulator(level); // CraftBukkit - Use BlockStateListPopulator
                BlockPos.breadthFirstTraversal(startPos, 6, 65, (pos, consumer) -> {
        """);
        source.replace("before SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/call getBlockState", "after SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/call getFluidState", """
                        // CraftBukkit start
                        BlockState state = blockList.getBlockState(pos);
                        FluidState fluidState = blockList.getFluidState(pos);
                        // CraftBukkit end
        """);
        source.replace("SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/call isEmpty", """
                        } else if (state.getBlock() instanceof BucketPickup bucketPickup && !bucketPickup.pickupBlock(null, blockList, pos, state).isEmpty()) { // CraftBukkit
        """);
        source.replace("SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/call setBlockAndUpdate [1/2]", """
                                blockList.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()); // CraftBukkit
        """);
        source.replace("before SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/call hasBlockEntity", "after SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/call setBlockAndUpdate [2/2]", """
                                // CraftBukkit start
                                // BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
                                // dropResources(state, level, pos, blockEntity);
                                blockList.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                                // CraftBukkit end
        """);
        source.replace("SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/int_literal [2/2]", """
                });
                // CraftBukkit start
                java.util.List<org.bukkit.craftbukkit.block.CraftBlockState> snapshots = blockList.getSnapshotBlocks(); // Is a clone
                if (!snapshots.isEmpty()) {
                    final org.bukkit.block.Block sponge = org.bukkit.craftbukkit.block.CraftBlock.at(level, startPos);

                    org.bukkit.event.block.SpongeAbsorbEvent event = new org.bukkit.event.block.SpongeAbsorbEvent(sponge, (java.util.List<org.bukkit.block.BlockState>) (java.util.List) snapshots);
                    if (!event.callEvent()) {
                        return false;
                    }

                    for (org.bukkit.craftbukkit.block.CraftBlockState snapshot : snapshots) {
                        BlockPos blockPos = snapshot.getPosition();
                        BlockState state = level.getBlockState(blockPos);
                        FluidState fluidState = level.getFluidState(blockPos);

                        if (!fluidState.is(FluidTags.WATER)) {
                        } else if (state.getBlock() instanceof BucketPickup bucketPickup && !bucketPickup.pickupBlock(null, level, blockPos, state).isEmpty()) {
                        } else if (state.getBlock() instanceof LiquidBlock) {
                        } else if (state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT) || state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS)) {
                            BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(blockPos) : null;

                            if (snapshot.getHandle().isAir()) {
                                dropResources(state, level, blockPos, blockEntity);
                            }
                        }
                        snapshot.place(snapshot.getFlags());
                    }

                    return true;
                }
                return false;
                // CraftBukkit end
        """);
    }
}
