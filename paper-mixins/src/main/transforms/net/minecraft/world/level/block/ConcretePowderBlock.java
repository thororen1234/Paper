package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConcretePowderBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ConcretePowderBlock/onLand(Level, BlockPos, BlockState, BlockState, FallingBlockEntity)/call setBlockAndUpdate", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level, pos, this.concrete.defaultBlockState(), Block.UPDATE_ALL); // CraftBukkit
        """);
        source.replace("ConcretePowderBlock/getStateForPlacement(BlockPlaceContext)/call getLevel", "        Level level = context.getLevel(); // Paper\n");
        source.replace("ConcretePowderBlock/getStateForPlacement(BlockPlaceContext)/call shouldSolidify", """
                // CraftBukkit start
                if (shouldSolidify(level, pos, replacedBlock)) {
                    // TODO: An event factory call for methods like this
                    org.bukkit.craftbukkit.block.CraftBlockState snapshot = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(level, pos);
                    snapshot.setBlock(this.concrete.defaultBlockState());

                    org.bukkit.event.block.BlockFormEvent event = new org.bukkit.event.block.BlockFormEvent(snapshot.getBlock(), snapshot);
                    event.callEvent();

                    if (!event.isCancelled()) {
                        return snapshot.getHandle();
                    }
                }
                // CraftBukkit end
                return super.getStateForPlacement(context);
        """);
        source.replace("ConcretePowderBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/conditional_expression", """
                // CraftBukkit start
                if (touchesLiquid(level, pos)) {
                    // Suppress during worldgen
                    if (!(level instanceof Level world1)) {
                        return this.concrete.defaultBlockState();
                    }
                    org.bukkit.craftbukkit.block.CraftBlockState snapshot = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(world1, pos);
                    snapshot.setBlock(this.concrete.defaultBlockState());

                    org.bukkit.event.block.BlockFormEvent event = new org.bukkit.event.block.BlockFormEvent(snapshot.getBlock(), snapshot);
                    world1.getCraftServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        return snapshot.getHandle();
                    }
                }

                return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
                // CraftBukkit end
        """);
    }
}
