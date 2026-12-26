package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBehaviour implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BlockBehaviour/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", """
                org.spigotmc.AsyncCatcher.catchOp("block onPlace"); // Spigot
        """);
        source.insert("before BlockBehaviour/onRemove(BlockState, Level, BlockPos, BlockState, boolean)", """
            // CraftBukkit start
            protected void onPlace(BlockState iblockdata, Level world, BlockPos blockposition, BlockState iblockdata1, boolean flag, @Nullable net.minecraft.world.item.context.UseOnContext context) {
                this.onPlace(iblockdata, world, blockposition, iblockdata1, flag);
            }
            // CraftBukkit end

        """);
        source.insert("head BlockBehaviour/onRemove(BlockState, Level, BlockPos, BlockState, boolean)", """
                org.spigotmc.AsyncCatcher.catchOp("block remove"); // Spigot
        """);
        source.replace("head BlockBehaviour/onExplosionHit(BlockState, ServerLevel, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)", "after BlockBehaviour/onExplosionHit(BlockState, ServerLevel, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)/call isAir", """
                if (!state.isAir() && explosion.getBlockInteraction() != Explosion.BlockInteraction.TRIGGER_BLOCK && state.isDestroyable()) { // Paper - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.replace("before BlockBehaviour/onExplosionHit(BlockState, ServerLevel, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)/equal_to", "after BlockBehaviour/onExplosionHit(BlockState, ServerLevel, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)/call radius", """
                        // CraftBukkit start - add yield
                        if (explosion instanceof net.minecraft.world.level.ServerExplosion serverExplosion && serverExplosion.yield < 1.0F) {
                            builder.withParameter(LootContextParams.EXPLOSION_RADIUS, 1.0F / serverExplosion.yield);
                            // CraftBukkit end
        """);
        source.replace("head BlockBehaviour/canBeReplaced(BlockState, BlockPlaceContext)", "tail BlockBehaviour/canBeReplaced(BlockState, BlockPlaceContext)", """
                return state.canBeReplaced() && (useContext.getItemInHand().isEmpty() || !useContext.getItemInHand().is(this.asItem())) && (state.isDestroyable() || (useContext.getPlayer() != null && useContext.getPlayer().getAbilities().instabuild)); // Paper - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.replace("before BlockBehaviour/BlockStateBase", "after BlockBehaviour/BlockStateBase/use Block", """
            public abstract static class BlockStateBase extends StateHolder<Block, BlockState> implements ca.spottedleaf.moonrise.patches.starlight.blockstate.StarlightAbstractBlockState, ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState { // Paper - rewrite chunk system // Paper - optimise collisions
        """);
        source.insert("before BlockBehaviour/BlockStateBase/<init>(Block, Reference2ObjectArrayMap<Property<?>, Comparable<?>>, MapCodec<BlockState>)", """
                // Paper start - rewrite chunk system
                private boolean isConditionallyFullOpaque;

                @Override
                public final boolean starlight$isConditionallyFullOpaque() {
                    return this.isConditionallyFullOpaque;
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
                private boolean emptyConstantCollisionShape;
                private VoxelShape constantCollisionShape;

                private static void initCaches(final VoxelShape shape, final boolean neighbours) {
                    ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape).moonrise$isFullBlock();
                    ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape).moonrise$occludesFullBlock();
                    shape.toAabbs();
                    if (!shape.isEmpty()) {
                        shape.bounds();
                    }
                    if (neighbours) {
                        for (final Direction direction : DIRECTIONS_CACHED) {
                            initCaches(((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape).moonrise$getFaceShapeClamped(direction), false);
                            initCaches(shape.getFaceShape(direction), false);
                        }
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
                public final boolean moonrise$emptyContextCollisionShape() {
                    return this.emptyConstantCollisionShape;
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
                public final VoxelShape moonrise$getConstantContextCollisionShape() {
                    return this.constantCollisionShape;
                }
                // Paper end - optimise collisions

        """);
        source.insert("after BlockBehaviour/BlockStateBase/<init>(Block, Reference2ObjectArrayMap<Property<?>, Comparable<?>>, MapCodec<BlockState>)", """
                // Paper start - Perf: impl cached craft block data, lazy load to fix issue with loading at the wrong time
                @Nullable
                private org.bukkit.craftbukkit.block.data.CraftBlockData cachedCraftBlockData;

                public org.bukkit.craftbukkit.block.data.CraftBlockData createCraftBlockData() {
                    if (this.cachedCraftBlockData == null) this.cachedCraftBlockData = org.bukkit.craftbukkit.block.data.CraftBlockData.createData(this.asState());
                    return (org.bukkit.craftbukkit.block.data.CraftBlockData) this.cachedCraftBlockData.clone();
                }
                // Paper end - Perf: impl cached craft block data, lazy load to fix issue with loading at the wrong time

        """);
        source.insert("before BlockBehaviour/BlockStateBase/initCache()", """
                protected boolean shapeExceedsCube = true; // Paper - moved from actual method to here
        """);
        source.insert("after BlockBehaviour/BlockStateBase/initCache()/if [1/2]", """
                    this.shapeExceedsCube = this.cache == null || this.cache.largeCollisionShape; // Paper - moved from actual method to here
        """);
        source.insert("tail BlockBehaviour/BlockStateBase/initCache()", """
                    // Paper start - rewrite chunk system
                    this.isConditionallyFullOpaque = this.canOcclude & this.useShapeForLightOcclusion;
                    // Paper end - rewrite chunk system
                    // Paper start - optimise collisions
                    if (this.cache != null) {
                        final VoxelShape collisionShape = this.cache.collisionShape;
                        if (this.isAir()) {
                            this.constantCollisionShape = Shapes.empty();
                        } else {
                            this.constantCollisionShape = null;
                        }
                        this.occludesFullBlock = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)collisionShape).moonrise$occludesFullBlock();
                        this.emptyCollisionShape = collisionShape.isEmpty();
                        this.emptyConstantCollisionShape = this.constantCollisionShape != null && this.constantCollisionShape.isEmpty();
                        // init caches
                        initCaches(collisionShape, true);
                        if (this.constantCollisionShape != null) {
                            initCaches(this.constantCollisionShape, true);
                        }
                    } else {
                        this.occludesFullBlock = false;
                        this.emptyCollisionShape = false;
                        this.emptyConstantCollisionShape = false;
                        this.constantCollisionShape = null;
                    }

                    if (this.occlusionShape != null) {
                        initCaches(this.occlusionShape, true);
                    }
                    if (this.occlusionShapesByFace != null) {
                        for (final VoxelShape shape : this.occlusionShapesByFace) {
                            initCaches(shape, true);
                        }
                    }
                    // Paper end - optimise collisions
        """);
        source.insert("after BlockBehaviour/BlockStateBase/isSolid()", """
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
        source.replace("before BlockBehaviour/BlockStateBase/useShapeForLightOcclusion()", "after BlockBehaviour/BlockStateBase/useShapeForLightOcclusion()/modifiers", """
                public final boolean useShapeForLightOcclusion() { // Paper - Perf: Final for inlining
        """);
        source.replace("before BlockBehaviour/BlockStateBase/getLightEmission()", "after BlockBehaviour/BlockStateBase/getLightEmission()/modifiers", """
                public final int getLightEmission() { // Paper - Perf: Final for inlining
        """);
        source.replace("before BlockBehaviour/BlockStateBase/isAir()", "after BlockBehaviour/BlockStateBase/isAir()/modifiers", """
                public final boolean isAir() { // Paper - Perf: Final for inlining
        """);
        source.replace("head BlockBehaviour/BlockStateBase/getPistonPushReaction()", "tail BlockBehaviour/BlockStateBase/getPistonPushReaction()", """
                    return !this.isDestroyable() ? PushReaction.BLOCK : this.pushReaction; // Paper - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.replace("before BlockBehaviour/BlockStateBase/canOcclude()", "after BlockBehaviour/BlockStateBase/canOcclude()/modifiers", """
                public final boolean canOcclude() { // Paper - Perf: Final for inlining
        """);
        source.replace("head BlockBehaviour/BlockStateBase/onPlace(Level, BlockPos, BlockState, boolean)", "tail BlockBehaviour/BlockStateBase/onPlace(Level, BlockPos, BlockState, boolean)", """
                    // CraftBukkit start
                    this.onPlace(level, pos, oldState, movedByPiston, null);
                }

                public void onPlace(Level level, BlockPos pos, BlockState oldState, boolean movedByPiston, @Nullable net.minecraft.world.item.context.UseOnContext context) {
                    this.getBlock().onPlace(this.asState(), level, pos, oldState, movedByPiston, context);
                    // CraftBukkit end
        """);
        source.insert("tail BlockBehaviour/BlockStateBase/spawnAfterBreak(ServerLevel, BlockPos, ItemStack, boolean)", """
                    if (dropExperience) {this.getBlock().popExperience(level, pos, this.getBlock().getExpDrop(this.asState(), level, pos, stack, true));} // Paper - Properly handle xp dropping
        """);
        source.replace("before BlockBehaviour/BlockStateBase/getFluidState()", "after BlockBehaviour/BlockStateBase/getFluidState()/modifiers", """
                public final FluidState getFluidState() { // Paper - Perf: Final for inlining
        """);
        source.replace("before BlockBehaviour/BlockStateBase/isRandomlyTicking()", "after BlockBehaviour/BlockStateBase/isRandomlyTicking()/modifiers", """
                public final boolean isRandomlyTicking() { // Paper - Perf: Final for inlining
        """);
    }
}
