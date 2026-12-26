package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoveBlockGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RemoveBlockGoal/getPosWithBlock(BlockPos, BlockGetter)/pos", "head RemoveBlockGoal/getPosWithBlock(BlockPos, BlockGetter)/block [2/5]", """
                net.minecraft.world.level.block.state.BlockState block = world.getBlockStateIfLoaded(pos); // Paper - Prevent AI rules from loading chunks
                if (block == null) return null; // Paper - Prevent AI rules from loading chunks
                if (block.is(this.blockToRemove)) { // Paper - Prevent AI rules from loading chunks
        """);
        source.replace("before RemoveBlockGoal/getPosWithBlock(BlockPos, BlockGetter)/if [2/2]", "head RemoveBlockGoal/getPosWithBlock(BlockPos, BlockGetter)/block [5/5]", """
                        net.minecraft.world.level.block.state.BlockState block2 = world.getBlockStateIfLoaded(blockposition1); // Paper - Prevent AI rules from loading chunks
                        if (block2 != null && block2.is(this.blockToRemove)) { // Paper - Prevent AI rules from loading chunks
        """);
        source.replace("after RemoveBlockGoal/isValidTarget(LevelReader, BlockPos)/pos", "after RemoveBlockGoal/isValidTarget(LevelReader, BlockPos)/call getX", """
                ChunkAccess ichunkaccess = world.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4); // Paper - Prevent AI rules from loading chunks
        """);
    }
}
