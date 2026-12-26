package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoveBlockGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RemoveBlockGoal/tick()/boolean_literal", """
                        // CraftBukkit start - Step on eggs
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityInteractEvent(this.removerMob, org.bukkit.craftbukkit.block.CraftBlock.at(level, posWithBlock))) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("after RemoveBlockGoal/getPosWithBlock(BlockPos, BlockGetter)/pos", "after RemoveBlockGoal/getPosWithBlock(BlockPos, BlockGetter)/call is [1/2]", """
                net.minecraft.world.level.block.state.BlockState block = level.getBlockStateIfLoaded(pos); // Paper - Prevent AI rules from loading chunks
                if (block == null) return null; // Paper - Prevent AI rules from loading chunks
                if (block.is(this.blockToRemove)) { // Paper - Prevent AI rules from loading chunks
        """);
        source.replace("after RemoveBlockGoal/getPosWithBlock(BlockPos, BlockGetter)/blockPos", "after RemoveBlockGoal/getPosWithBlock(BlockPos, BlockGetter)/call is [2/2]", """
                        net.minecraft.world.level.block.state.BlockState block2 = level.getBlockStateIfLoaded(blockPos); // Paper - Prevent AI rules from loading chunks
                        if (block2 != null && block2.is(this.blockToRemove)) { // Paper - Prevent AI rules from loading chunks
        """);
        source.replace("head RemoveBlockGoal/isValidTarget(LevelReader, BlockPos)/block", "after RemoveBlockGoal/isValidTarget(LevelReader, BlockPos)/chunk", """
                ChunkAccess chunk = level.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4); // Paper - Prevent AI rules from loading chunks
        """);
    }
}
