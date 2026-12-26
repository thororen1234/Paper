package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FireBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/call getValue", """
                // CraftBukkit start
                if (!(level instanceof ServerLevel)) return this.canSurvive(state, level, pos) ? this.getStateWithAge(level, pos, state.getValue(AGE)) : Blocks.AIR.defaultBlockState(); // Paper - don't fire events in world generation
                if (!this.canSurvive(state, level, pos)) {
                    // Suppress during worldgen
                    if (!(level instanceof Level world)) {
                        return Blocks.AIR.defaultBlockState();
                    }
                    org.bukkit.craftbukkit.block.CraftBlockState snapshot = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(world, pos);
                    snapshot.setBlock(Blocks.AIR.defaultBlockState());

                    org.bukkit.event.block.BlockFadeEvent event = new org.bukkit.event.block.BlockFadeEvent(snapshot.getBlock(), snapshot);
                    world.getCraftServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        return snapshot.getHandle();
                    }
                }
                return this.getStateWithAge(level, pos, state.getValue(AGE)); // Paper - don't fire events in world generation; diff on change, see "don't fire events in world generation"
                // CraftBukkit end
        """);
        source.replace("FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call getRandom", """
                level.scheduleTick(pos, this, getFireTickDelay(level)); // Paper - Add fire-tick-delay option
        """);
        source.replace("FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call removeBlock [1/4]", """
                        this.fireExtinguished(level, pos); // CraftBukkit - invalid place location
        """);
        source.replace("FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call removeBlock [2/4]", """
                        this.fireExtinguished(level, pos); // CraftBukkit - extinguished by rain
        """);
        source.replace("FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call removeBlock [3/4]", """
                                    this.fireExtinguished(level, pos); // CraftBukkit
        """);
        source.replace("FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call removeBlock [4/4]", """
                                this.fireExtinguished(level, pos); // CraftBukkit
        """);
        source.replace("before FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call east", "after FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call south", """
                        // CraftBukkit start - add source blockPos to burn calls
                        this.checkBurnOut(level, pos.east(), 300 + extra, random, age, pos);
                        this.checkBurnOut(level, pos.west(), 300 + extra, random, age, pos);
                        this.checkBurnOut(level, pos.below(), 250 + extra, random, age, pos);
                        this.checkBurnOut(level, pos.above(), 250 + extra, random, age, pos);
                        this.checkBurnOut(level, pos.north(), 300 + extra, random, age, pos);
                        this.checkBurnOut(level, pos.south(), 300 + extra, random, age, pos);
                        // CraftBukkit end - add source blockPos to burn calls
        """);
        source.replace("FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call getStateWithAge", """
                                                // CraftBukkit start - Call to stop spread of fire
                                                if (!level.getBlockState(testPos).is(Blocks.FIRE)) {
                                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, testPos, pos).isCancelled()) {
                                                        continue;
                                                    }

                                                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, testPos, this.getStateWithAge(level, testPos, spreadAge), UPDATE_ALL); // CraftBukkit
                                                }
                                                // CraftBukkit end
        """);
        source.replace("FireBlock/checkBurnOut(Level, BlockPos, int, RandomSource, int)/pos", """
            private void checkBurnOut(final Level level, final BlockPos pos, final int chance, final RandomSource random, final int age, final BlockPos sourcePos) { // CraftBukkit add sourcePos
        """);
        if (source.version().equals("26.3")) {
            source.insert("before FireBlock/checkBurnOut(Level, BlockPos, int, RandomSource, int)/call isRainingAt", """

                        // CraftBukkit start
                        org.bukkit.block.Block burnBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                        org.bukkit.block.Block sourceBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, sourcePos);

                        org.bukkit.event.block.BlockBurnEvent event = new org.bukkit.event.block.BlockBurnEvent(burnBlock, sourceBlock);
                        if (!event.callEvent()) {
                            return;
                        }

                        if (oldState.getBlock() instanceof TntBlock && !org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, pos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.FIRE, null, sourcePos)) {
                            return;
                        }
                        // CraftBukkit end
            """);
        } else {
            source.insert("before FireBlock/checkBurnOut(Level, BlockPos, int, RandomSource, int)/call isRainingAt", """

                        // CraftBukkit start
                        org.bukkit.block.Block burnBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                        org.bukkit.block.Block sourceBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, sourcePos);

                        org.bukkit.event.block.BlockBurnEvent event = new org.bukkit.event.block.BlockBurnEvent(burnBlock, sourceBlock);
                        if (!event.callEvent()) {
                            return;
                        }

                        if (oldState.getBlock() instanceof TntBlock && !org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, pos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.FIRE, null, sourcePos)) {
                            return;
                        }
                        // CraftBukkit end
                        // Paper start - TNTPrimeEvent; fire it while the TNT is still there, so cancelling it leaves the TNT
                        if (oldState.getBlock() instanceof TntBlock && !new com.destroystokyo.paper.event.block.TNTPrimeEvent(burnBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.FIRE, null).callEvent()) {
                            return;
                        }
                        // Paper end - TNTPrimeEvent
            """);
        }
        source.replace("FireBlock/checkBurnOut(Level, BlockPos, int, RandomSource, int)/call getStateWithAge", """
                        // Paper start - Add BlockSpreadEvent for fire spread
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, sourcePos, pos, this.getStateWithAge(level, pos, newAge), UPDATE_ALL)) {
                            return;
                        }
                        // Paper end - Add BlockSpreadEvent for fire spread
        """);
        if (source.version().equals("26.3")) {
            source.replace("FireBlock/checkBurnOut(Level, BlockPos, int, RandomSource, int)/call removeBlock", """
                            if (!oldState.is(Blocks.TNT)) level.removeBlock(pos, false); // Paper - TNTPrimeEvent; We might be cancelling it below, move the setAir down
            """);
            source.insert("before FireBlock/checkBurnOut(Level, BlockPos, int, RandomSource, int)/call prime", """
                            // Paper start - TNTPrimeEvent
                            org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                            if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.FIRE, null).callEvent()) {
                                return;
                            }
                            level.removeBlock(pos, false);
                            // Paper end - TNTPrimeEvent
            """);
        }
        source.replace("before FireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/pos", "after FireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call getRandom", """
            // CraftBukkit start
            protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston, final net.minecraft.world.item.context.UseOnContext context) {
                super.onPlace(state, level, pos, oldState, movedByPiston, context);
                // CraftBukkit end
                level.scheduleTick(pos, this, FireBlock.getFireTickDelay(level)); // Paper - Add fire-tick-delay option
        """);
        source.replace("before FireBlock/getFireTickDelay(RandomSource)", "after FireBlock/getFireTickDelay(RandomSource)/call nextInt", """
            private static int getFireTickDelay(final Level level) { // Paper - Add fire-tick-delay option
                return level.paperConfig().environment.fireTickDelay + level.getRandom().nextInt(10); // Paper - Add fire-tick-delay option
        """);
    }
}
