package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BushBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access LevelReader", """
        import net.minecraft.world.level.Level;
        """);
        source.replace("head BushBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/block", "tail BushBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)", """
               // CraftBukkit start
               if (!state.canSurvive(level, pos)) {
                   // Suppress during worldgen
                   if (!(level instanceof net.minecraft.server.level.ServerLevel world1 && world1.hasPhysicsEvent) || !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPhysicsEvent(world1, pos).isCancelled()) { // Paper
                       return Blocks.AIR.defaultBlockState();
                   }
               }
               return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
               // CraftBukkit end
        """);
    }
}
