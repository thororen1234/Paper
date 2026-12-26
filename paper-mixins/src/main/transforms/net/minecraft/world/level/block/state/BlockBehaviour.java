package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBehaviour implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockBehaviour/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/pos", """
                org.spigotmc.AsyncCatcher.catchOp("block onPlace"); // Spigot
        """);
        source.insert("before BlockBehaviour/onExplosionHit(BlockState, ServerLevel, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)", """
            // CraftBukkit start
            protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston, net.minecraft.world.item.context.@Nullable UseOnContext context) {
                this.onPlace(state, level, pos, oldState, movedByPiston);
            }
            // CraftBukkit end

        """);
        source.replace("BlockBehaviour/onExplosionHit(BlockState, ServerLevel, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)/call isAir", """
                if (!state.isAir() && explosion.getBlockInteraction() != Explosion.BlockInteraction.TRIGGER_BLOCK && state.isDestroyable()) { // Paper - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.replace("before BlockBehaviour/onExplosionHit(BlockState, ServerLevel, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)/equal_to", "after BlockBehaviour/onExplosionHit(BlockState, ServerLevel, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)/call radius", """
                        // CraftBukkit start - add yield
                        if (explosion instanceof net.minecraft.world.level.ServerExplosion serverExplosion && serverExplosion.yield < 1.0F) {
                            params.withParameter(LootContextParams.EXPLOSION_RADIUS, 1.0F / serverExplosion.yield);
                            // CraftBukkit end
        """);
        source.replace("BlockBehaviour/canBeReplaced(BlockState, BlockPlaceContext)/call is", """
                return state.canBeReplaced() && (context.getItemInHand().isEmpty() || !context.getItemInHand().is(this.asItem())) && (state.isDestroyable() || (context.getPlayer() != null && context.getPlayer().getAbilities().instabuild)); // Paper - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.replace("BlockBehaviour/BlockStateBase/use Block", """
            public abstract static class BlockStateBase extends StateHolder<Block, BlockState> implements TypedInstance<Block>, ca.spottedleaf.moonrise.patches.starlight.blockstate.StarlightAbstractBlockState, ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState { // Paper - rewrite chunk system // Paper - optimise collisions
        """);
        source.insert("before BlockBehaviour/BlockStateBase/<init>(Block, Property<?>[], Comparable<?>[])", """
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
                private boolean isSpecialCollidingBlock;

                private static boolean isSpecialCollidingBlock(final net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase block) {
                    // note: cannot reference Blocks here, as Blocks#<clinit> initialises the state caches in parallel
                    return block.hasLargeCollisionShape() || block.getBlock() instanceof net.minecraft.world.level.block.piston.MovingPistonBlock;
                }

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

                @Override
                public final boolean moonrise$isSpecialCollidingBlock() {
                    return this.isSpecialCollidingBlock;
                }
                // Paper end - optimise collisions

                // Paper start - optimise TypedInstance
                private final Block blockOwner;
                private final Holder.Reference<Block> reference;
                // Paper end - optimise TypedInstance

        """);
        source.insert("before BlockBehaviour/BlockStateBase/<init>(Block, Property<?>[], Comparable<?>[])/properties", """
                    // Paper start - optimise TypedInstance
                    this.blockOwner = owner;
                    this.reference = owner.builtInRegistryHolder();
                    // Paper end - optimise TypedInstance
        """);
        source.insert("before BlockBehaviour/BlockStateBase/calculateSolid()", """
                // Paper start - Perf: impl cached craft block data, lazy load to fix issue with loading at the wrong time
                private org.bukkit.craftbukkit.block.data.@Nullable CraftBlockData cachedBlockData;

                public org.bukkit.craftbukkit.block.data.CraftBlockData asBlockData() {
                    if (this.cachedBlockData == null) this.cachedBlockData = org.bukkit.craftbukkit.block.data.CraftBlockData.createData(this.asState());
                    return (org.bukkit.craftbukkit.block.data.CraftBlockData) this.cachedBlockData.clone();
                }
                // Paper end - Perf: impl cached craft block data, lazy load to fix issue with loading at the wrong time

        """);
        source.insert("before BlockBehaviour/BlockStateBase/initCache()", """
                protected boolean shapeExceedsCube = true; // Paper - moved from actual method to here
        """);
        source.insert("after BlockBehaviour/BlockStateBase/initCache()/if [1/2]", """
                    this.shapeExceedsCube = this.cache == null || this.cache.largeCollisionShape; // Paper - moved from actual method to here
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("BlockBehaviour/BlockStateBase/initCache()/call empty", """
                        this.occlusionShape = this.canOcclude ? ca.spottedleaf.moonrise.patches.collisions.shape.ShapeInterner.intern(this.owner.getOcclusionShape(this.asState())) : Shapes.empty(); // Paper - optimise collisions
            """);
            source.replace("BlockBehaviour/BlockStateBase/initCache()/call ordinal", """
                                this.occlusionShapesByFace[direction.ordinal()] = ca.spottedleaf.moonrise.patches.collisions.shape.ShapeInterner.intern(this.occlusionShape.getFaceShape(direction)); // Paper - optimise collisions
            """);
        }
        source.insert("after BlockBehaviour/BlockStateBase/initCache()/call getLightDampening", """
                    // Paper start - rewrite chunk system
                    this.isConditionallyFullOpaque = this.canOcclude & this.useShapeForLightOcclusion;
                    // Paper end - rewrite chunk system
                    // Paper start - optimise collisions
                    this.isSpecialCollidingBlock = isSpecialCollidingBlock(this);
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
        source.replace("BlockBehaviour/BlockStateBase/getBlock()/use this", "            return this.blockOwner; // Paper - optimise TypedInstance\n");
        source.replace("BlockBehaviour/BlockStateBase/typeHolder()/call getBlock", """
                    return this.reference; // Paper - optimise TypedInstance
                }

                // Paper start - optimise TypedInstance
                @Override
                public final java.util.stream.Stream<net.minecraft.tags.TagKey<Block>> tags() {
                    return this.reference.tags();
                }

                @Override
                public final boolean is(final net.minecraft.tags.TagKey<Block> tag) {
                    return this.reference.is(tag);
        """);
        source.insert("before BlockBehaviour/BlockStateBase/isSolid()", """
                @Override
                public final boolean is(final net.minecraft.core.HolderSet<Block> set) {
                    return set.contains(this.reference);
                }

                @Override
                public final boolean is(final Block rawType) {
                    return this.blockOwner == rawType;
                }

                @Override
                public final boolean is(final Holder<Block> type) {
                    return this.reference == type;
                }

                @Override
                public final boolean is(final net.minecraft.resources.ResourceKey<Block> type) {
                    return this.reference.is(type);
                }
                // Paper end - optimise TypedInstance

        """);
        source.insert("before BlockBehaviour/BlockStateBase/isValidSpawn(BlockGetter, BlockPos, EntityType<?>)", """
                // Paper start - Protect Bedrock and End Portal/Frames from being destroyed
                public final boolean isDestroyable() {
                    return this.getBlock().isDestroyable();
                }
                // Paper end - Protect Bedrock and End Portal/Frames from being destroyed

        """);
        source.replace("before BlockBehaviour/BlockStateBase/hasLargeCollisionShape()", "after BlockBehaviour/BlockStateBase/hasLargeCollisionShape()/equal_to", """
                public final boolean hasLargeCollisionShape() { // Paper
                    return this.shapeExceedsCube; // Paper - moved into shape cache init
        """);
        source.replace("BlockBehaviour/BlockStateBase/useShapeForLightOcclusion()/modifiers", """
                public final boolean useShapeForLightOcclusion() { // Paper - Perf: Final for inlining
        """);
        source.replace("BlockBehaviour/BlockStateBase/getLightEmission()/modifiers", """
                public final int getLightEmission() { // Paper - Perf: Final for inlining
        """);
        source.replace("BlockBehaviour/BlockStateBase/isAir()/modifiers", "        public final boolean isAir() { // Paper - Perf: Final for inlining\n");
        source.replace("BlockBehaviour/BlockStateBase/getMapColor(BlockGetter, BlockPos)/use this", """
                    return this.mapColor; // Paper - diff on change - ensure level and pos are never used for CraftBlockData#getMapColor
        """);
        source.replace("BlockBehaviour/BlockStateBase/getPistonPushReaction()/use this", """
                    return !this.isDestroyable() ? PushReaction.IMMOVEABLE : this.pushReaction; // Paper - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.replace("BlockBehaviour/BlockStateBase/canOcclude()/modifiers", "        public final boolean canOcclude() { // Paper - Perf: Final for inlining\n");
        source.replace("BlockBehaviour/BlockStateBase/onPlace(Level, BlockPos, BlockState, boolean)/call onPlace", """
                    // CraftBukkit start
                    this.onPlace(level, pos, oldState, movedByPiston, null);
                }

                public void onPlace(Level level, BlockPos pos, BlockState oldState, boolean movedByPiston, net.minecraft.world.item.context.@Nullable UseOnContext context) {
                    this.getBlock().onPlace(this.asState(), level, pos, oldState, movedByPiston, context);
                    // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("after BlockBehaviour/BlockStateBase/spawnAfterBreak(ServerLevel, BlockPos, ItemStack, boolean)/call asState", """
                        if (dropExperience) this.getBlock().popExperience(level, pos, this.getBlock().getExpDrop(this.asState(), level, pos, tool, true)); // Paper - Properly handle xp dropping
            """);
        } else {
            source.insert("after BlockBehaviour/BlockStateBase/spawnAfterBreak(ServerLevel, BlockPos, ItemStack, boolean, Entity)/call asState", """
                        if (dropExperience) this.getBlock().popExperience(level, pos, this.getBlock().getExpDrop(this.asState(), level, pos, tool, true)); // Paper - Properly handle xp dropping
            """);
        }
        source.replace("BlockBehaviour/BlockStateBase/getFluidState()/use FluidState", """
                public final FluidState getFluidState() { // Paper - Perf: Final for inlining
        """);
        source.replace("BlockBehaviour/BlockStateBase/isRandomlyTicking()/modifiers", """
                public final boolean isRandomlyTicking() { // Paper - Perf: Final for inlining
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("BlockBehaviour/BlockStateBase/Cache/<init>(BlockState)/call empty", """
                            this.collisionShape = ca.spottedleaf.moonrise.patches.collisions.shape.ShapeInterner.intern(block.getCollisionShape(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty())); // Paper - optimise collisions
            """);
        }
    }
}
