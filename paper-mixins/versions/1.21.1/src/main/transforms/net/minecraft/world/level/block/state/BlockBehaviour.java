package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBehaviour implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BlockBehaviour/onExplosionHit(BlockState, Level, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)", "after BlockBehaviour/onExplosionHit(BlockState, Level, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)/call isAir", """
                if (!state.isAir() && explosion.getBlockInteraction() != Explosion.BlockInteraction.TRIGGER_BLOCK && state.isDestroyable()) { // Paper - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.replace("head BlockBehaviour/canBeReplaced(BlockState, BlockPlaceContext)", "tail BlockBehaviour/canBeReplaced(BlockState, BlockPlaceContext)", """
                return state.canBeReplaced() && (context.getItemInHand().isEmpty() || !context.getItemInHand().is(this.asItem())) && (state.isDestroyable() || (context.getPlayer() != null && context.getPlayer().getAbilities().instabuild)); // Paper - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.replace("before BlockBehaviour/BlockStateBase", "head BlockBehaviour/BlockStateBase", """
            public abstract static class BlockStateBase extends StateHolder<Block, BlockState> implements ca.spottedleaf.moonrise.patches.starlight.blockstate.StarlightAbstractBlockState, ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState { // Paper - rewrite chunk system // Paper - optimise collisions
        """);
        source.insert("before BlockBehaviour/BlockStateBase/<init>(Block, Reference2ObjectArrayMap<Property<?>, Comparable<?>>, MapCodec<BlockState>)", """
                // Paper start - rewrite chunk system
                private int opacityIfCached;
                private boolean isConditionallyFullOpaque;

                @Override
                public final boolean starlight$isConditionallyFullOpaque() {
                    return this.isConditionallyFullOpaque;
                }

                @Override
                public final int starlight$getOpacityIfCached() {
                    return this.opacityIfCached;
                }
                // Paper end - rewrite chunk system
                // Paper start - optimise collisions
                private static final int RANDOM_OFFSET = 704237939;
                private static final Direction[] DIRECTIONS_CACHED = Direction.values();
                private static final java.util.concurrent.atomic.AtomicInteger ID_GENERATOR = new java.util.concurrent.atomic.AtomicInteger();
                private final int id1 = it.unimi.dsi.fastutil.HashCommon.murmurHash3(it.unimi.dsi.fastutil.HashCommon.murmurHash3(ID_GENERATOR.getAndIncrement() + RANDOM_OFFSET) + RANDOM_OFFSET);
                private final int id2 = it.unimi.dsi.fastutil.HashCommon.murmurHash3(it.unimi.dsi.fastutil.HashCommon.murmurHash3(ID_GENERATOR.getAndIncrement() + RANDOM_OFFSET) + RANDOM_OFFSET);
                private boolean occludesFullBlock;
                private boolean emptyCollisionShape;
                private VoxelShape constantCollisionShape;
                private AABB constantAABBCollision;

                private static void initCaches(final VoxelShape shape) {
                    ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape).moonrise$isFullBlock();
                    ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape).moonrise$occludesFullBlock();
                    shape.toAabbs();
                    if (!shape.isEmpty()) {
                        shape.bounds();
                    }
                }

                @Override
                public final boolean moonrise$hasCache() {
                    return this.cache != null;
                }

                @Override
                public final boolean moonrise$occludesFullBlock() {
                    return this.occludesFullBlock;
                }

                @Override
                public final boolean moonrise$emptyCollisionShape() {
                    return this.emptyCollisionShape;
                }

                @Override
                public final int moonrise$uniqueId1() {
                    return this.id1;
                }

                @Override
                public final int moonrise$uniqueId2() {
                    return this.id2;
                }

                @Override
                public final VoxelShape moonrise$getConstantCollisionShape() {
                    return this.constantCollisionShape;
                }

                @Override
                public final AABB moonrise$getConstantCollisionAABB() {
                    return this.constantAABBCollision;
                }
                // Paper end - optimise collisions

        """);
        source.insert("after BlockBehaviour/BlockStateBase/<init>(Block, Reference2ObjectArrayMap<Property<?>, Comparable<?>>, MapCodec<BlockState>)", """
                // Paper start - Perf: impl cached craft block data, lazy load to fix issue with loading at the wrong time
                private org.bukkit.craftbukkit.block.data.CraftBlockData cachedCraftBlockData;

                public org.bukkit.craftbukkit.block.data.CraftBlockData createCraftBlockData() {
                    if (cachedCraftBlockData == null) cachedCraftBlockData = org.bukkit.craftbukkit.block.data.CraftBlockData.createData(asState());
                    return (org.bukkit.craftbukkit.block.data.CraftBlockData) cachedCraftBlockData.clone();
                }
                // Paper end - Perf: impl cached craft block data, lazy load to fix issue with loading at the wrong time
        """);
        source.insert("before BlockBehaviour/BlockStateBase/initCache()", """
                protected boolean shapeExceedsCube = true; // Paper - moved from actual method to here
        """);
        source.insert("after BlockBehaviour/BlockStateBase/initCache()/if", """
                    this.shapeExceedsCube = this.cache == null || this.cache.largeCollisionShape; // Paper - moved from actual method to here
        """);
        source.insert("tail BlockBehaviour/BlockStateBase/initCache()", """
                    // Paper start - rewrite chunk system
                    this.isConditionallyFullOpaque = this.canOcclude & this.useShapeForLightOcclusion;
                    this.opacityIfCached = this.cache == null || this.isConditionallyFullOpaque ? -1 : this.cache.lightBlock;
                    // Paper end - rewrite chunk system
                    // Paper start - optimise collisions
                    if (this.cache != null) {
                        final VoxelShape collisionShape = this.cache.collisionShape;
                        try {
                            this.constantCollisionShape = this.getCollisionShape(null, null, null);
                            this.constantAABBCollision = this.constantCollisionShape == null ? null : ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)this.constantCollisionShape).moonrise$getSingleAABBRepresentation();
                        } catch (final Throwable throwable) {
                            this.constantCollisionShape = null;
                            this.constantAABBCollision = null;
                        }
                        this.occludesFullBlock = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)collisionShape).moonrise$occludesFullBlock();
                        this.emptyCollisionShape = collisionShape.isEmpty();
                        // init caches
                        initCaches(collisionShape);
                        if (collisionShape != Shapes.empty() && collisionShape != Shapes.block()) {
                            for (final Direction direction : DIRECTIONS_CACHED) {
                                // initialise the directional face shape cache as well
                                final VoxelShape shape = Shapes.getFaceShape(collisionShape, direction);
                                initCaches(shape);
                            }
                        }
                        if (this.cache.occlusionShapes != null) {
                            for (final VoxelShape shape : this.cache.occlusionShapes) {
                                initCaches(shape);
                            }
                        }
                    } else {
                        this.occludesFullBlock = false;
                        this.emptyCollisionShape = false;
                        this.constantCollisionShape = null;
                        this.constantAABBCollision = null;
                    }
                    // Paper end - optimise collisions
        """);
        source.insert("before BlockBehaviour/BlockStateBase/isValidSpawn(BlockGetter, BlockPos, EntityType<?>)", """
                // Paper start - Protect Bedrock and End Portal/Frames from being destroyed
                public final boolean isDestroyable() {
                    return getBlock().isDestroyable();
                }
                // Paper end - Protect Bedrock and End Portal/Frames from being destroyed

        """);
        source.replace("before BlockBehaviour/BlockStateBase/hasLargeCollisionShape()", "tail BlockBehaviour/BlockStateBase/hasLargeCollisionShape()", """
                public final boolean hasLargeCollisionShape() { // Paper
                    return this.shapeExceedsCube; // Paper - moved into shape cache init
        """);
        source.replace("before BlockBehaviour/BlockStateBase/useShapeForLightOcclusion()", "head BlockBehaviour/BlockStateBase/useShapeForLightOcclusion()", """
                public final boolean useShapeForLightOcclusion() { // Paper - Perf: Final for inlining
        """);
        source.replace("before BlockBehaviour/BlockStateBase/getLightEmission()", "head BlockBehaviour/BlockStateBase/getLightEmission()", """
                public final int getLightEmission() { // Paper - Perf: Final for inlining
        """);
        source.replace("before BlockBehaviour/BlockStateBase/isAir()", "head BlockBehaviour/BlockStateBase/isAir()", """
                public final boolean isAir() { // Paper - Perf: Final for inlining
        """);
        source.replace("head BlockBehaviour/BlockStateBase/getPistonPushReaction()", "tail BlockBehaviour/BlockStateBase/getPistonPushReaction()", """
                    return !this.isDestroyable() ? PushReaction.BLOCK : this.pushReaction; // Paper - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.replace("before BlockBehaviour/BlockStateBase/canOcclude()", "head BlockBehaviour/BlockStateBase/canOcclude()", """
                public final boolean canOcclude() { // Paper - Perf: Final for inlining
        """);
        source.insert("tail BlockBehaviour/BlockStateBase/spawnAfterBreak(ServerLevel, BlockPos, ItemStack, boolean)", """
                    if (dropExperience) {getBlock().popExperience(world, pos, this.getBlock().getExpDrop(asState(), world, pos, tool, true));} // Paper - Properly handle xp dropping
        """);
        source.replace("before BlockBehaviour/BlockStateBase/getFluidState()", "head BlockBehaviour/BlockStateBase/getFluidState()", """
                public final FluidState getFluidState() { // Paper - Perf: Final for inlining
        """);
        source.replace("before BlockBehaviour/BlockStateBase/isRandomlyTicking()", "head BlockBehaviour/BlockStateBase/isRandomlyTicking()", """
                public final boolean isRandomlyTicking() { // Paper - Perf: Final for inlining
        """);
    }
}
