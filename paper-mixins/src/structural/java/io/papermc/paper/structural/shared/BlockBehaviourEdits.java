package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class BlockBehaviourEdits {

    private BlockBehaviourEdits() {
    }

    public static void addChunkSystemState(final Source source) {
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
    }

    public static void cacheShapeBounds(final Source source) {
        source.insert("before BlockBehaviour/BlockStateBase/initCache()", """
                // Paper start
                protected boolean shapeExceedsCube = true;
                public final boolean shapeExceedsCube() {
                    return this.shapeExceedsCube;
                }
                // Paper end
                // Paper start - starlight
                protected int opacityIfCached = -1;
                // ret -1 if opacity is dynamic, or -1 if the block is conditionally full opaque, else return opacity in [0, 15]
                public final int getOpacityIfCached() {
                    return this.opacityIfCached;
                }

                protected final boolean conditionallyFullOpaque;
                public final boolean isConditionallyFullOpaque() {
                    return this.conditionallyFullOpaque;
                }
                // Paper end - starlight
                // Paper start - optimise collisions
                private static final int RANDOM_OFFSET = 704237939;
                private static final Direction[] DIRECTIONS_CACHED = Direction.values();
                private static final java.util.concurrent.atomic.AtomicInteger ID_GENERATOR = new java.util.concurrent.atomic.AtomicInteger();
                private final int id1, id2;
                private boolean occludesFullBlock;
                private boolean emptyCollisionShape;
                private VoxelShape constantCollisionShape;
                private AABB constantAABBCollision;
                private static void initCaches(final VoxelShape shape) {
                    shape.isFullBlock();
                    shape.occludesFullBlock();
                    shape.toAabbs();
                    if (!shape.isEmpty()) {
                        shape.bounds();
                    }
                }

                public final boolean hasCache() {
                    return this.cache != null;
                }

                public final boolean occludesFullBlock() {
                    return this.occludesFullBlock;
                }

                public final boolean emptyCollisionShape() {
                    return this.emptyCollisionShape;
                }

                public final int uniqueId1() {
                    return this.id1;
                }

                public final int uniqueId2() {
                    return this.id2;
                }

                public final VoxelShape getConstantCollisionShape() {
                    return this.constantCollisionShape;
                }

                public final AABB getConstantCollisionAABB() {
                    return this.constantAABBCollision;
                }
                // Paper end - optimise collisions

        """);
    }
}
