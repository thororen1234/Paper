package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Shapes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail Shapes/block", "after Shapes/BLOCK", """
            }); public static VoxelShape getFullUnoptimisedCube() { return BLOCK; } // Paper - OBFHELPER
        """);
        source.insert("after Shapes/EMPTY", """
            public static final io.papermc.paper.voxel.AABBVoxelShape BLOCK_OPTIMISED = new io.papermc.paper.voxel.AABBVoxelShape(new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)); // Paper
        """);
        source.replace("head Shapes/block()", "tail Shapes/block()", """
                return BLOCK_OPTIMISED; // Paper
        """);
        //? if >= 1.18.2 {
        source.replace("before Shapes/create(double, double, double, double, double, double)/i", "after Shapes/create(double, double, double, double, double, double)/if [2/3]", """
                    return new io.papermc.paper.voxel.AABBVoxelShape(new AABB(minX, minY, minZ, maxX, maxY, maxZ)); // Paper
        """);
        //?} else {
        /*source.replace("head Shapes/create(double, double, double, double, double, double)", "tail Shapes/create(double, double, double, double, double, double)", """
                return new io.papermc.paper.voxel.AABBVoxelShape(new AABB(minX, minY, minZ, maxX, maxY, maxZ)); // Paper
        """);
        *///?}
        source.replace("head Shapes/create(AABB)", "tail Shapes/create(AABB)", """
                return new io.papermc.paper.voxel.AABBVoxelShape(box); // Paper
        """);
        source.insert("head Shapes/joinIsNotEmpty(VoxelShape, VoxelShape, BooleanOp)", """
                // Paper start - optimise voxelshape
                if (predicate == BooleanOp.AND) {
                    if (shape1 instanceof io.papermc.paper.voxel.AABBVoxelShape && shape2 instanceof io.papermc.paper.voxel.AABBVoxelShape) {
                        return io.papermc.paper.util.CollisionUtil.voxelShapeIntersect(((io.papermc.paper.voxel.AABBVoxelShape)shape1).aabb, ((io.papermc.paper.voxel.AABBVoxelShape)shape2).aabb);
                    } else if (shape1 instanceof io.papermc.paper.voxel.AABBVoxelShape && shape2 instanceof ArrayVoxelShape) {
                        return ((ArrayVoxelShape)shape2).intersects(((io.papermc.paper.voxel.AABBVoxelShape)shape1).aabb);
                    } else if (shape2 instanceof io.papermc.paper.voxel.AABBVoxelShape && shape1 instanceof ArrayVoxelShape) {
                        return ((ArrayVoxelShape)shape1).intersects(((io.papermc.paper.voxel.AABBVoxelShape)shape2).aabb);
                    }
                }
                return joinIsNotEmptyVanilla(shape1, shape2, predicate);
            }
            public static boolean joinIsNotEmptyVanilla(VoxelShape shape1, VoxelShape shape2, BooleanOp predicate) {
                // Paper end - optimise voxelshape
        """);
        //? if < 1.18.2 {
        /*source.replace("after Shapes/collide(AABB, LevelReader, double, CollisionContext, AxisCycle, Stream<VoxelShape>)/call set", "after Shapes/collide(AABB, LevelReader, double, CollisionContext, AxisCycle, Stream<VoxelShape>)/call is", """
                                        BlockState blockState = world.getTypeIfLoaded(mutableBlockPos); // Paper
                                        if (blockState == null) return 0.0D; // Paper
                                        if (!blockState.isAir() && (s != 1 || blockState.hasLargeCollisionShape()) && (s != 2 || blockState.is(Blocks.MOVING_PISTON))) { // Paper
        """);
        *///?}
        source.insert("head Shapes/getFaceShape(VoxelShape, Direction)", """
                // Paper start - optimise shape creation here for lighting, as this shape is going to be used
                // for transparency checks
                if (shape == BLOCK || shape == BLOCK_OPTIMISED) {
                    return BLOCK_OPTIMISED;
                } else if (shape == empty()) {
                    return empty();
                }

                if (shape instanceof io.papermc.paper.voxel.AABBVoxelShape) {
                    final AABB box = ((io.papermc.paper.voxel.AABBVoxelShape)shape).aabb;
                    switch (direction) {
                        case WEST: // -X
                        case EAST: { // +X
                            final boolean useEmpty = direction == Direction.EAST ? !DoubleMath.fuzzyEquals(box.maxX, 1.0, io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON) :
                                    !DoubleMath.fuzzyEquals(box.minX, 0.0, io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON);
                            return useEmpty ? empty() : new io.papermc.paper.voxel.AABBVoxelShape(new AABB(0.0, box.minY, box.minZ, 1.0, box.maxY, box.maxZ)).optimize();
                        }
                        case DOWN: // -Y
                        case UP: { // +Y
                            final boolean useEmpty = direction == Direction.UP ? !DoubleMath.fuzzyEquals(box.maxY, 1.0, io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON) :
                                    !DoubleMath.fuzzyEquals(box.minY, 0.0, io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON);
                            return useEmpty ? empty() : new io.papermc.paper.voxel.AABBVoxelShape(new AABB(box.minX, 0.0, box.minZ, box.maxX, 1.0, box.maxZ)).optimize();
                        }
                        case NORTH: // -Z
                        case SOUTH: { // +Z
                            final boolean useEmpty = direction == Direction.SOUTH ? !DoubleMath.fuzzyEquals(box.maxZ, 1.0, io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON) :
                                    !DoubleMath.fuzzyEquals(box.minZ,0.0, io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON);
                            return useEmpty ? empty() : new io.papermc.paper.voxel.AABBVoxelShape(new AABB(box.minX, box.minY, 0.0, box.maxX, box.maxY, 1.0)).optimize();
                        }
                    }
                }

                // fall back to vanilla
                return getFaceShapeVanilla(shape, direction);
            }
            public static VoxelShape getFaceShapeVanilla(VoxelShape shape, Direction direction) {
                // Paper end
        """);
        source.replace("Shapes/getFaceShape(VoxelShape, Direction)/type_cast", """
                    return (VoxelShape)(!bl ? empty() : new SliceShape(shape, axis, i).optimize().optimize()); // Paper - first optimize converts to ArrayVoxelShape, second optimize could convert to AABBVoxelShape
        """);
        source.insert("head Shapes/faceShapeOccludes(VoxelShape, VoxelShape)", """
                // Paper start - try to optimise for the case where the shapes do _not_ occlude
                // which is _most_ of the time in lighting
                if (one == getFullUnoptimisedCube() || one == BLOCK_OPTIMISED
                        || two == getFullUnoptimisedCube() || two == BLOCK_OPTIMISED) {
                    return true;
                }
                boolean v1Empty = one == empty();
                boolean v2Empty = two == empty();
                if (v1Empty && v2Empty) {
                    return false;
                }
                if ((one instanceof io.papermc.paper.voxel.AABBVoxelShape || v1Empty)
                    && (two instanceof io.papermc.paper.voxel.AABBVoxelShape || v2Empty)) {
                    if (!v1Empty && !v2Empty && (one != two)) {
                        AABB boundingBox1 = ((io.papermc.paper.voxel.AABBVoxelShape)one).aabb;
                        AABB boundingBox2 = ((io.papermc.paper.voxel.AABBVoxelShape)two).aabb;
                        // can call it here in some cases

                        // check overall bounding box
                        double minY = Math.min(boundingBox1.minY, boundingBox2.minY);
                        double maxY = Math.max(boundingBox1.maxY, boundingBox2.maxY);
                        if (minY > io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON || maxY < (1 - io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON)) {
                            return false;
                        }
                        double minX = Math.min(boundingBox1.minX, boundingBox2.minX);
                        double maxX = Math.max(boundingBox1.maxX, boundingBox2.maxX);
                        if (minX > io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON || maxX < (1 - io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON)) {
                            return false;
                        }
                        double minZ = Math.min(boundingBox1.minZ, boundingBox2.minZ);
                        double maxZ = Math.max(boundingBox1.maxZ, boundingBox2.maxZ);
                        if (minZ > io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON || maxZ < (1 - io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON)) {
                            return false;
                        }
                        // fall through to full merge check
                    } else {
                        AABB boundingBox = v1Empty ? ((io.papermc.paper.voxel.AABBVoxelShape)two).aabb : ((io.papermc.paper.voxel.AABBVoxelShape)one).aabb;
                        // check if the bounding box encloses the full cube
                        return (boundingBox.minY <= io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON && boundingBox.maxY >= (1 - io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON)) &&
                               (boundingBox.minX <= io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON && boundingBox.maxX >= (1 - io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON)) &&
                               (boundingBox.minZ <= io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON && boundingBox.maxZ >= (1 - io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON));
                    }
                }
                return faceShapeOccludesVanilla(one, two);
            }
            public static boolean faceShapeOccludesVanilla(VoxelShape one, VoxelShape two) {
                // Paper end
        """);
        source.replace("head Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)", "before Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)/i", """
            private static IndexMerger createIndexMerger(int size, DoubleList first, DoubleList second, boolean includeFirst, boolean includeSecond) { // Paper - private
                // Paper start - fast track the most common scenario
                // doublelist is usually a DoubleArrayList with Infinite head/tails that falls to the final else clause
                // This is actually the most common path, so jump to it straight away
                if (first.getDouble(0) == Double.NEGATIVE_INFINITY && first.getDouble(first.size() - 1) == Double.POSITIVE_INFINITY) {
                    return new IndirectMerger(first, second, includeFirst, includeSecond);
                }
                // Split out rest to hopefully inline the above
                return lessCommonMerge(size, first, second, includeFirst, includeSecond);
            }

            private static IndexMerger lessCommonMerge(int size, DoubleList first, DoubleList second, boolean includeFirst, boolean includeSecond) {
        """);
        source.insert("after Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)/j", """
                // Paper note - Rewrite below as optimized order if instead of nasty ternary
        """);
        source.replace("before Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)/if [3/4]", "head Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)/block [4/6]", """
                // Paper start - Identical happens more often than Disjoint
                if (i == j && Objects.equals(first, second)) {
                    if (first instanceof IdenticalMerger) {
                        return (IndexMerger) first;
                    } else if (second instanceof IdenticalMerger) {
                        return (IndexMerger) second;
                    }
                    return new IdenticalMerger(first);
                } else if (first.getDouble(i) < second.getDouble(0) - 1.0E-7D) {
        """);
        source.replace("Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)/equal_to", """
                    return new IndirectMerger(first, second, includeFirst, includeSecond);
        """);
        source.insert("tail Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)", """
                // Paper end
        """);
    }
}
