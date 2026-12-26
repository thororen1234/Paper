package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoveBlockGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RemoveBlockGoal/tick()/call removeBlock", """
                        // CraftBukkit start - Step on eggs
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityInteractEvent(this.removerMob, org.bukkit.craftbukkit.block.CraftBlock.at(level, eatPos))) {
                            this.ticksSinceReachedGoal++;
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("RemoveBlockGoal/getPosWithBlock(BlockPos, BlockGetter)/call is [1/2]", """
                net.minecraft.world.level.block.state.BlockState state = level.getBlockStateIfLoaded(pos); // Paper - Prevent AI rules from loading chunks
                if (state == null) return null; // Paper - Prevent AI rules from loading chunks
                if (state.is(this.blockToRemove)) { // Paper - Prevent AI rules from loading chunks
        """);
        source.replace("RemoveBlockGoal/getPosWithBlock(BlockPos, BlockGetter)/call is [2/2]", """
                    net.minecraft.world.level.block.state.BlockState neighborState = level.getBlockStateIfLoaded(neighborPos); // Paper - Prevent AI rules from loading chunks
                    if (neighborState != null && neighborState.is(this.blockToRemove)) { // Paper - Prevent AI rules from loading chunks
        """);
        source.replace("RemoveBlockGoal/isValidTarget(LevelReader, BlockPos)/call getX", """
                ChunkAccess chunk = level.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4); // Paper - Prevent AI rules from loading chunks
        """);
    }
}
