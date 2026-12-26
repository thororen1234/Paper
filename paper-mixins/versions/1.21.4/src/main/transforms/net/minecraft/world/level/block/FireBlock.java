package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access BlockGetter", """
        import net.minecraft.world.item.context.UseOnContext;
        """);
        source.replace("head FireBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/block", "tail FireBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)", """
                // CraftBukkit start
                if (!(level instanceof ServerLevel)) return this.canSurvive(state, level, pos) ? (BlockState) this.getStateWithAge(level, pos, (Integer) state.getValue(FireBlock.AGE)) : Blocks.AIR.defaultBlockState(); // Paper - don't fire events in world generation
                if (!this.canSurvive(state, level, pos)) {
                    // Suppress during worldgen
                    if (!(level instanceof Level world1)) {
                        return Blocks.AIR.defaultBlockState();
                    }
                    org.bukkit.craftbukkit.block.CraftBlockState blockState = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(world1, pos);
                    blockState.setData(Blocks.AIR.defaultBlockState());

                    org.bukkit.event.block.BlockFadeEvent event = new org.bukkit.event.block.BlockFadeEvent(blockState.getBlock(), blockState);
                    world1.getCraftServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        return blockState.getHandle();
                    }
                }
                return this.getStateWithAge(level, pos, (Integer) state.getValue(FireBlock.AGE)); // Paper - don't fire events in world generation; diff on change, see "don't fire events in world generation"
                // CraftBukkit end
        """);
        source.replace("FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/access random", """
                level.scheduleTick(pos, (Block) this, FireBlock.getFireTickDelay(level)); // Paper - Add fire-tick-delay option
        """);
        source.replace("after FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call canSurvive", "tail FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [3/18]", """
                        this.fireExtinguished(level, pos); // CraftBukkit - invalid place location
        """);
        source.replace("after FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/access UP", "tail FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [9/18]", """
                                    this.fireExtinguished(level, pos); // CraftBukkit - extinguished by rain
        """);
        source.replace("after FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to", "after FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/use pos [12/20]", """
                                this.fireExtinguished(level, pos); // CraftBukkit
        """);
        source.replace("before FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call east", "after FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call south", """
                        // CraftBukkit start - add source blockposition to burn calls
                        this.checkBurnOut(level, pos.east(), 300 + i, random, ageValue, pos);
                        this.checkBurnOut(level, pos.west(), 300 + i, random, ageValue, pos);
                        this.checkBurnOut(level, pos.below(), 250 + i, random, ageValue, pos);
                        this.checkBurnOut(level, pos.above(), 250 + i, random, ageValue, pos);
                        this.checkBurnOut(level, pos.north(), 300 + i, random, ageValue, pos);
                        this.checkBurnOut(level, pos.south(), 300 + i, random, ageValue, pos);
                        // CraftBukkit end
        """);
        source.replace("FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/use min1", """
                                                // CraftBukkit start - Call to stop spread of fire
                                                if (level.getBlockState(mutableBlockPos).getBlock() != Blocks.FIRE) {
                                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, mutableBlockPos, pos).isCancelled()) {
                                                        continue;
                                                    }

                                                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, mutableBlockPos, this.getStateWithAge(level, mutableBlockPos, min1), 3); // CraftBukkit
                                                }
                                                // CraftBukkit end
        """);
        source.replace("before FireBlock/checkBurnOut(Level, BlockPos, int, RandomSource, int)", "after FireBlock/checkBurnOut(Level, BlockPos, int, RandomSource, int)/age", """
            private void checkBurnOut(Level level, BlockPos pos, int chance, RandomSource random, int age, BlockPos sourceposition) { // CraftBukkit add sourceposition
        """);
        source.insert("before FireBlock/checkBurnOut(Level, BlockPos, int, RandomSource, int)/conditional_and", """

                    // CraftBukkit start
                    org.bukkit.block.Block theBlock = level.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ());
                    org.bukkit.block.Block sourceBlock = level.getWorld().getBlockAt(sourceposition.getX(), sourceposition.getY(), sourceposition.getZ());

                    org.bukkit.event.block.BlockBurnEvent event = new org.bukkit.event.block.BlockBurnEvent(theBlock, sourceBlock);
                    level.getCraftServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }

                    if (blockState.getBlock() instanceof TntBlock && !org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, pos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.FIRE, null, sourceposition)) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("FireBlock/checkBurnOut(Level, BlockPos, int, RandomSource, int)/boolean_literal", """
                        if (!blockState.is(Blocks.TNT)) level.removeBlock(pos, false); // Paper - TNTPrimeEvent; We might be cancelling it below, move the setAir down
        """);
        source.insert("before FireBlock/checkBurnOut(Level, BlockPos, int, RandomSource, int)/call explode", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                        if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.FIRE, null).callEvent()) {
                            return;
                        }
                        level.removeBlock(pos, false);
                        // Paper end - TNTPrimeEvent
        """);
        source.replace("head FireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", "tail FireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", """
            protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving, UseOnContext context) {
                super.onPlace(state, level, pos, oldState, isMoving, context);
                // CraftBukkit end
                level.scheduleTick(pos, this, FireBlock.getFireTickDelay(level)); // Paper - Add fire-tick-delay option
        """);
        source.replace("before FireBlock/getFireTickDelay(RandomSource)", "tail FireBlock/getFireTickDelay(RandomSource)", """
            private static int getFireTickDelay(Level world) { // Paper - Add fire-tick-delay option
                return world.paperConfig().environment.fireTickDelay + world.random.nextInt(10); // Paper - Add fire-tick-delay option
        """);
    }
}
