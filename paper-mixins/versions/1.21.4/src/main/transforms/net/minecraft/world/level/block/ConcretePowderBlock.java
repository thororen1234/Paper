package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConcretePowderBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ConcretePowderBlock/onLand(Level, BlockPos, BlockState, BlockState, FallingBlockEntity)/use this", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level, pos, this.concrete.defaultBlockState(), 3); // CraftBukkit
        """);
        source.replace("head ConcretePowderBlock/getStateForPlacement(BlockPlaceContext)/block", "after ConcretePowderBlock/getStateForPlacement(BlockPlaceContext)/level", """
                Level level = context.getLevel(); // Paper
        """);
        source.replace("before ConcretePowderBlock/getStateForPlacement(BlockPlaceContext)/return", "tail ConcretePowderBlock/getStateForPlacement(BlockPlaceContext)", """
                // CraftBukkit start
                if (!ConcretePowderBlock.shouldSolidify(level, clickedPos, blockState)) {
                    return super.getStateForPlacement(context);
                }

                // TODO: An event factory call for methods like this
                org.bukkit.craftbukkit.block.CraftBlockState craftBlockState = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState((net.minecraft.world.level.LevelAccessor) level, clickedPos);
                craftBlockState.setData(this.concrete.defaultBlockState());

                org.bukkit.event.block.BlockFormEvent event = new org.bukkit.event.block.BlockFormEvent(craftBlockState.getBlock(), craftBlockState);
                level.getServer().server.getPluginManager().callEvent(event);

                if (!event.isCancelled()) {
                    return craftBlockState.getHandle();
                }

                return super.getStateForPlacement(context);
                // CraftBukkit end
        """);
        source.replace("head ConcretePowderBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/block", "tail ConcretePowderBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)", """
                // CraftBukkit start
                if (ConcretePowderBlock.touchesLiquid(level, pos)) {
                    // Suppress during worldgen
                    if (!(level instanceof Level world1)) {
                        return this.concrete.defaultBlockState();
                    }
                    org.bukkit.craftbukkit.block.CraftBlockState blockState = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(world1, pos);
                    blockState.setData(this.concrete.defaultBlockState());

                    org.bukkit.event.block.BlockFormEvent event = new org.bukkit.event.block.BlockFormEvent(blockState.getBlock(), blockState);
                    world1.getCraftServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        return blockState.getHandle();
                    }
                }

                return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
                // CraftBukkit end
        """);
    }
}
