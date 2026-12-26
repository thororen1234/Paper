package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VegetationBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VegetationBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/conditional_expression", """
                // CraftBukkit start
                if (!state.canSurvive(level, pos)) {
                    // Suppress during worldgen
                    if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel && serverLevel.hasPhysicsEvent) || !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPhysicsEvent(serverLevel, pos).isCancelled()) { // Paper
                        return Blocks.AIR.defaultBlockState();
                    }
                }
                return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
                // CraftBukkit end
        """);
    }
}
