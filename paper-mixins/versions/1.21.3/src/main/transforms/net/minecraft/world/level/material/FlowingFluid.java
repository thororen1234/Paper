package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlowingFluid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail FlowingFluid/<init>()", """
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
        source.insert("after FlowingFluid/spreadToSides(ServerLevel, BlockPos, FluidState, BlockState)/call relative", """
                        final BlockState blockStateIfLoaded = world.getBlockStateIfLoaded(blockposition1); // Paper - Prevent chunk loading from fluid flowing
                        if (blockStateIfLoaded == null) continue; // Paper - Prevent chunk loading from fluid flowing
        """);
        source.replace("FlowingFluid/spreadToSides(ServerLevel, BlockPos, FluidState, BlockState)/use fluid1", """
                        this.spreadTo(world, blockposition1, blockStateIfLoaded, enumdirection, fluid1); // Paper - Prevent chunk loading from fluid flowing
        """);
        source.replace("FlowingFluid/getNewLiquid(ServerLevel, BlockPos, BlockState)/iblockdata1", """
                    BlockState iblockdata1 = world.getBlockStateIfLoaded(blockposition_mutableblockposition1); // Paper - Prevent chunk loading from fluid flowing
                    if (iblockdata1 == null) continue; // Paper - Prevent chunk loading from fluid flowing
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/voxelshape", """
            // Paper start - fluid method optimisations
            private static boolean canPassThroughWall(final Direction direction, final BlockGetter level,
                                                     final BlockPos fromPos, final BlockState fromState,
                                                     final BlockPos toPos, final BlockState toState) {
                if (((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)fromState).moonrise$emptyCollisionShape() & ((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)toState).moonrise$emptyCollisionShape()) {
                    // don't even try to cache simple cases
                    return true;
                }
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [1/8]", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/equal_to [1/4]", """
                if (((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)fromState).moonrise$occludesFullBlock() | ((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)toState).moonrise$occludesFullBlock()) {
                    // don't even try to cache simple cases
        """);
        source.replace("tail FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/block [2/13]", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/fluidtypeflowing_a", """
                }
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [5/8]", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/b0", """
                final ca.spottedleaf.moonrise.patches.collisions.util.FluidOcclusionCacheKey[] cache = ((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)fromState).moonrise$hasCache() & ((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)toState).moonrise$hasCache() ?
                    COLLISION_OCCLUSION_CACHE.get() : null;
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [6/8]", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [4/7]", """
                final int keyIndex
                    = (((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)fromState).moonrise$uniqueId1() ^ ((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)toState).moonrise$uniqueId2() ^ ((ca.spottedleaf.moonrise.patches.collisions.util.CollisionDirection)(Object)direction).moonrise$uniqueId())
                    & (COLLISION_OCCLUSION_CACHE_SIZE - 1);
        """);
        source.replace("FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/flag", """
                if (cache != null) {
                    final ca.spottedleaf.moonrise.patches.collisions.util.FluidOcclusionCacheKey cached = cache[keyIndex];
                    if (cached != null && cached.first() == fromState && cached.second() == toState && cached.direction() == direction) {
                        return cached.result();
                    }
                }
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [7/8]", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [7/7]", """
                final VoxelShape shape1 = fromState.getCollisionShape(level, fromPos);
                final VoxelShape shape2 = toState.getCollisionShape(level, toPos);
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/call putAndMoveToFirst", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [6/7]", """
                final boolean result = !Shapes.mergedFaceOccludes(shape1, shape2, direction);
        """);
        source.replace("before FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/return [5/5]", "after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)/if [2/7]", """
                if (cache != null) {
                    // we can afford to replace in-use keys more often due to the excessive caching the collision patch does in mergedFaceOccludes
                    cache[keyIndex] = new ca.spottedleaf.moonrise.patches.collisions.util.FluidOcclusionCacheKey(fromState, toState, direction, result);
        """);
        source.insert("tail FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)", """

                return result;
        """);
        source.insert("after FlowingFluid/canPassThroughWall(Direction, BlockGetter, BlockPos, BlockState, BlockPos, BlockState)", """
            // Paper end - fluid method optimisations
        """);
        source.replace("head FlowingFluid/getFlowing(int, boolean)", "tail FlowingFluid/getFlowing(int, boolean)", """
                // Paper start - fluid method optimisations
                final int amount = level;
                if (!this.init) {
                    this.init();
                }
                final int index = (falling ? 1 : 0) | ((amount - MIN_LEVEL) << 1);
                return this.flowingLookUp[index];
                // Paper end - fluid method optimisations
        """);
        source.replace("head FlowingFluid/getSource(boolean)", "tail FlowingFluid/getSource(boolean)", """
                // Paper start - fluid method optimisations
                if (!this.init) {
                    this.init();
                }
                return falling ? this.sourceFalling : this.sourceNotFalling;
                // Paper end - fluid method optimisations
        """);
        source.replace("FlowingFluid/spreadTo(LevelAccessor, BlockPos, BlockState, Direction, FluidState)/use this", """
                        this.beforeDestroyingBlock(world, pos, state, pos.relative(direction.getOpposite())); // Paper - Add BlockBreakBlockEvent
        """);
        source.insert("tail FlowingFluid/beforeDestroyingBlock(LevelAccessor, BlockPos, BlockState)", """
            protected void beforeDestroyingBlock(LevelAccessor world, BlockPos pos, BlockState state, BlockPos source) { beforeDestroyingBlock(world, pos, state); } // Paper - Add BlockBreakBlockEvent
        """);
        source.replace("FlowingFluid/getSlopeDistance(LevelReader, BlockPos, int, Direction, BlockState, FlowingFluid.SpreadContext)/iblockdata1", """
                        BlockState iblockdata1 = spreadCache.getBlockStateIfLoaded(blockposition1); // Paper - Prevent chunk loading from fluid flowing
                        if (iblockdata1 == null) continue; // Paper - Prevent chunk loading from fluid flowing
        """);
        source.replace("FlowingFluid/getSpread(ServerLevel, BlockPos, BlockState)/iblockdata1", """
                    BlockState iblockdata1 = world.getBlockStateIfLoaded(blockposition1); // Paper - Prevent chunk loading from fluid flowing
                    if (iblockdata1 == null) continue; // Paper - Prevent chunk loading from fluid flowing
        """);
        source.insert("after FlowingFluid/SpreadContext/getBlockState(BlockPos)", """
                // Paper start - Prevent chunk loading from fluid flowing
                public @javax.annotation.Nullable BlockState getBlockStateIfLoaded(BlockPos pos) {
                    return this.getBlockState(pos, this.getCacheKey(pos), false);
                }
                // Paper end - Prevent chunk loading from fluid flowing
        """);
        source.replace("head FlowingFluid/SpreadContext/getBlockState(BlockPos, short)", "tail FlowingFluid/SpreadContext/getBlockState(BlockPos, short)", """
                // Paper start - Prevent chunk loading from fluid flowing
                    return getBlockState(pos, packed, true);
                }
                private @javax.annotation.Nullable BlockState getBlockState(BlockPos pos, short packed, boolean load) {
                    BlockState blockState = this.stateCache.get(packed);
                    if (blockState == null) {
                        blockState = load ? level.getBlockState(pos) : level.getBlockStateIfLoaded(pos);
                        if (blockState != null) {
                            this.stateCache.put(packed, blockState);
                        }
                    }
                    return blockState;
                // Paper end - Prevent chunk loading from fluid flowing
        """);
    }
}
