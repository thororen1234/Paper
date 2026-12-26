package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlowingFluid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before FlowingFluid/createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState>)", """
                // Paper start - fluid method optimisations
                private FluidState sourceFalling;
                private FluidState sourceNotFalling;

                private static final int TOTAL_FLOWING_STATES = FALLING.getPossibleValues().size() * LEVEL.getPossibleValues().size();
                private static final int MIN_LEVEL = LEVEL.getPossibleValues().stream().sorted().findFirst().get().intValue();

                // index = (falling ? 1 : 0) + level*2
                private FluidState[] flowingLookUp;
                private volatile boolean init;

                private static final int COLLISION_OCCLUSION_CACHE_SIZE = 2048;
                private static final ThreadLocal<ca.spottedleaf.moonrise.patches.collisions.util.FluidOcclusionCacheKey[]> COLLISION_OCCLUSION_CACHE = ThreadLocal.withInitial(() -> new ca.spottedleaf.moonrise.patches.collisions.util.FluidOcclusionCacheKey[COLLISION_OCCLUSION_CACHE_SIZE]);


                /**
                 * Due to init order, we need to use callbacks to initialise our state
                 */
                private void init() {
                    synchronized (this) {
                        if (this.init) {
                            return;
                        }
                        this.flowingLookUp = new FluidState[TOTAL_FLOWING_STATES];
                        final FluidState defaultFlowState = this.getFlowing().defaultFluidState();
                        for (int i = 0; i < TOTAL_FLOWING_STATES; ++i) {
                            final int falling = i & 1;
                            final int level = (i >>> 1) + MIN_LEVEL;

                            this.flowingLookUp[i] = defaultFlowState.setValue(FALLING, falling == 1 ? Boolean.TRUE : Boolean.FALSE)
                                .setValue(LEVEL, Integer.valueOf(level));
                        }

                        final FluidState defaultFallState = this.getSource().defaultFluidState();
                        this.sourceFalling = defaultFallState.setValue(FALLING, Boolean.TRUE);
                        this.sourceNotFalling = defaultFallState.setValue(FALLING, Boolean.FALSE);

                        this.init = true;
                    }
                }
                // Paper end - fluid method optimisations

            """);
        } else {
            source.insert("before FlowingFluid/createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState>)", """
                // Paper start - fluid method optimisations
                private static final int TOTAL_FLOWING_STATES = LEVEL.getPossibleValues().size();
                private static final int MIN_LEVEL = LEVEL.getPossibleValues().stream().sorted().findFirst().get().intValue();

                // index = level - MIN_LEVEL
                private FluidState[] flowingLookUp;
                private volatile boolean init;

                private static final int COLLISION_OCCLUSION_CACHE_SIZE = 2048;
                private static final ThreadLocal<ca.spottedleaf.moonrise.patches.collisions.util.FluidOcclusionCacheKey[]> COLLISION_OCCLUSION_CACHE = ThreadLocal.withInitial(() -> new ca.spottedleaf.moonrise.patches.collisions.util.FluidOcclusionCacheKey[COLLISION_OCCLUSION_CACHE_SIZE]);


                /**
                 * Due to init order, we need to use callbacks to initialise our state
                 */
                private void init() {
                    synchronized (this) {
                        if (this.init) {
                            return;
                        }
                        this.flowingLookUp = new FluidState[TOTAL_FLOWING_STATES];
                        final FluidState defaultFlowState = this.defaultFluidState().setValue(SOURCE, Boolean.FALSE);
                        for (int i = 0; i < TOTAL_FLOWING_STATES; ++i) {
                            this.flowingLookUp[i] = defaultFlowState.setValue(LEVEL, Integer.valueOf(i + MIN_LEVEL));
                        }

                        this.init = true;
                    }
                }
                // Paper end - fluid method optimisations

            """);
        }
        source.insert("before FlowingFluid/spread(ServerLevel, BlockPos, BlockState, FluidState)/call spreadTo", """
                            // CraftBukkit start
                            org.bukkit.block.Block source = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                            org.bukkit.event.block.BlockFromToEvent event = new org.bukkit.event.block.BlockFromToEvent(source, org.bukkit.block.BlockFace.DOWN);
                            level.getCraftServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.replace("FlowingFluid/spreadToSides(ServerLevel, BlockPos, FluidState, BlockState)/call spreadTo", """
                        final BlockState neighborState = level.getBlockStateIfLoaded(neighborPos); // Paper - Prevent chunk loading from fluid flowing
                        if (neighborState == null) continue; // Paper - Prevent chunk loading from fluid flowing
                        // CraftBukkit start
                        org.bukkit.block.Block source = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                        org.bukkit.event.block.BlockFromToEvent event = new org.bukkit.event.block.BlockFromToEvent(source, org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(spread));
                        level.getCraftServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            continue;
                        }
                        // CraftBukkit end
                        this.spreadTo(level, neighborPos, neighborState, spread, newNeighborFluid); // Paper - Prevent chunk loading from fluid flowing
        """);
        source.replace("FlowingFluid/getNewLiquid(ServerLevel, BlockPos, BlockState)/blockState", """
                    BlockState blockState = level.getBlockStateIfLoaded(relativePos); // Paper - Prevent chunk loading from fluid flowing
                    if (blockState == null) continue; // Paper - Prevent chunk loading from fluid flowing
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [2/9]", """
            // Paper start - fluid method optimisations
            private static boolean canPassThroughWall(final Direction direction, final BlockGetter level,
                                                      final BlockPos fromPos, final BlockState fromState,
                                                      final BlockPos toPos, final BlockState toState) {
                if (((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)fromState).moonrise$emptyCollisionShape() & ((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)toState).moonrise$emptyCollisionShape()) {
                    // don't even try to cache simple cases
                    return true;
                }
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/sourceShape", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [3/9]", """
                if (((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)fromState).moonrise$occludesFullBlock() | ((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)toState).moonrise$occludesFullBlock()) {
                    // don't even try to cache simple cases
                    return false;
                }
        """);
        source.replace("FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [4/9]", """
                final ca.spottedleaf.moonrise.patches.collisions.util.FluidOcclusionCacheKey[] cache = ((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)fromState).moonrise$hasCache() & ((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)toState).moonrise$hasCache() ?
                        COLLISION_OCCLUSION_CACHE.get() : null;
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/cache", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [5/9]", """
                final int keyIndex
                        = (((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)fromState).moonrise$uniqueId1() ^ ((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)toState).moonrise$uniqueId2() ^ ((ca.spottedleaf.moonrise.patches.collisions.util.CollisionDirection)(Object)direction).moonrise$uniqueId())
                        & (COLLISION_OCCLUSION_CACHE_SIZE - 1);
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/key", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/use key [3/4]", """
                if (cache != null) {
                    final ca.spottedleaf.moonrise.patches.collisions.util.FluidOcclusionCacheKey cached = cache[keyIndex];
                    if (cached != null && cached.first() == fromState && cached.second() == toState && cached.direction() == direction) {
                        return cached.result();
        """);
        source.insert("after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [6/9]", "        }\n");
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/call mergedFaceOccludes", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [9/9]", """
                final VoxelShape shape1 = fromState.getCollisionShape(level, fromPos);
                final VoxelShape shape2 = toState.getCollisionShape(level, toPos);
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/call putAndMoveToFirst", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [8/9]", """
                final boolean result = !Shapes.mergedFaceOccludes(shape1, shape2, direction);
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/use result [2/2]", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/return [6/6]", """
                if (cache != null) {
                    // we can afford to replace in-use keys more often due to the excessive caching the collision patch does in mergedFaceOccludes
                    cache[keyIndex] = new ca.spottedleaf.moonrise.patches.collisions.util.FluidOcclusionCacheKey(fromState, toState, direction, result);
        """);
        source.insert("tail FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)", """

                return result;
        """);
        if (source.version().equals("26.3")) {
            source.insert("after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)", """
                // Paper end - fluid method optimisations

            """);
            source.replace("FlowingFluid/getFlowing(int, boolean)/call setValue", """
                    // Paper start - fluid method optimisations
                    if (!this.init) {
                        this.init();
                    }
                    final int index = (falling ? 1 : 0) | ((amount - MIN_LEVEL) << 1);
                    return this.flowingLookUp[index];
                    // Paper end - fluid method optimisations
            """);
            source.replace("FlowingFluid/getSource(boolean)/call setValue", """
                    // Paper start - fluid method optimisations
                    if (!this.init) {
                        this.init();
                    }
                    return falling ? this.sourceFalling : this.sourceNotFalling;
                    // Paper end - fluid method optimisations
            """);
            source.replace("FlowingFluid/spreadTo(LevelAccessor, BlockPos, BlockState, Direction, FluidState)/call beforeDestroyingBlock", """
                            this.beforeDestroyingBlock(level, pos, state, pos.relative(direction.getOpposite())); // Paper - Add BlockBreakBlockEvent
            """);
            source.insert("before FlowingFluid/beforeDestroyingBlock(LevelAccessor, BlockPos, BlockState)", """
                protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state, BlockPos source) { beforeDestroyingBlock(level, pos, state); } // Paper - Add BlockBreakBlockEvent

            """);
        } else {
            source.insert("after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)", """
                // Paper end - fluid method optimisations
            """);
            source.replace("FlowingFluid/getFlowing(int)/call setValue", """
                    // Paper start - fluid method optimisations
                    if (!this.init) {
                        this.init();
                    }
                    return this.flowingLookUp[amount - MIN_LEVEL];
                    // Paper end - fluid method optimisations
            """);
            source.replace("FlowingFluid/spreadTo(LevelAccessor, BlockPos, BlockState, Direction, FluidState)/call destroyBlock", """
                            level.destroyBlock(pos, true, null, Block.UPDATE_LIMIT, pos.relative(direction.getOpposite())); // Paper - Add BlockBreakBlockEvent
            """);
        }
        source.replace("FlowingFluid/getSlopeDistance(LevelReader, BlockPos, int, Direction, BlockState, FlowingFluid.SpreadContext)/call getBlockState", """
                        BlockState testState = context.getBlockStateIfLoaded(testPos); // Paper - Prevent chunk loading from fluid flowing
                        if (testState == null) continue; // Paper - Prevent chunk loading from fluid flowing
        """);
        source.replace("FlowingFluid/getSpread(ServerLevel, BlockPos, BlockState)/call getBlockState", """
                    BlockState testState = level.getBlockStateIfLoaded(testPos); // Paper - Prevent chunk loading from fluid flowing
                    if (testState == null) continue; // Paper - Prevent chunk loading from fluid flowing
        """);
        source.insert("after FlowingFluid/tick(ServerLevel, BlockPos, BlockState, FluidState)/call defaultBlockState", """
                        // CraftBukkit start
                        org.bukkit.event.block.FluidLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFluidLevelChangeEvent(level, pos, blockState);
                        if (event.isCancelled()) {
                            return;
                        }
                        blockState = ((org.bukkit.craftbukkit.block.data.CraftBlockData) event.getNewData()).getState();
                        // CraftBukkit end
        """);
        source.insert("after FlowingFluid/tick(ServerLevel, BlockPos, BlockState, FluidState)/call createLegacyBlock", """
                        // CraftBukkit start
                        org.bukkit.event.block.FluidLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFluidLevelChangeEvent(level, pos, blockState);
                        if (event.isCancelled()) {
                            return;
                        }
                        blockState = ((org.bukkit.craftbukkit.block.data.CraftBlockData) event.getNewData()).getState();
                        // CraftBukkit end
        """);
        source.insert("before FlowingFluid/SpreadContext/getBlockState(BlockPos, short)", """
                // Paper start - Prevent chunk loading from fluid flowing
                public @org.jspecify.annotations.Nullable BlockState getBlockStateIfLoaded(BlockPos pos) {
                    return this.getBlockState(pos, this.getCacheKey(pos), false);
                }
                // Paper end - Prevent chunk loading from fluid flowing

        """);
        source.replace("FlowingFluid/SpreadContext/getBlockState(BlockPos, short)/call getBlockState", """
                    // Paper start - Prevent chunk loading from fluid flowing
                    return this.getBlockState(pos, key, true);
                }

                private @org.jspecify.annotations.Nullable BlockState getBlockState(final BlockPos pos, final short key, final boolean load) {
                    BlockState blockState = this.stateCache.get(key);
                    if (blockState == null) {
                        blockState = load ? this.level.getBlockState(pos) : this.level.getBlockStateIfLoaded(pos);
                        if (blockState != null) {
                            this.stateCache.put(key, blockState);
                        }
                    }
                    return blockState;
                    // Paper end - Prevent chunk loading from fluid flowing
        """);
    }
}
