package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Shapes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Shapes/shape", """
                // Paper start - optimise collisions
                final DiscreteVoxelShape shape = new BitSetDiscreteVoxelShape(1, 1, 1);
        """);
        source.replace("Shapes/new CubeVoxelShape", """

                return new ArrayVoxelShape(
                    shape,
                    ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.ZERO_ONE, ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.ZERO_ONE, ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.ZERO_ONE
                );
                // Paper end - optimise collisions
        """);
        source.insert("before Shapes/box(double, double, double, double, double, double)", """
            // Paper start - optimise collisions
            private static final DoubleArrayList[] PARTS_BY_BITS = new DoubleArrayList[] {
                DoubleArrayList.wrap(generateCubeParts(1 << 0)),
                DoubleArrayList.wrap(generateCubeParts(1 << 1)),
                DoubleArrayList.wrap(generateCubeParts(1 << 2)),
                DoubleArrayList.wrap(generateCubeParts(1 << 3))
            };

            private static double[] generateCubeParts(final int parts) {
                // note: parts is a power of two, so we do not need to worry about loss of precision here
                // note: parts is from [2^0, 2^3]
                final double inc = 1.0 / (double)parts;

                final double[] ret = new double[parts + 1];
                double val = 0.0;
                for (int i = 0; i <= parts; ++i) {
                    ret[i] = val;
                    val += inc;
                }

                return ret;
            }

            private static boolean mergedMayOccludeBlock(final VoxelShape shape1, final VoxelShape shape2) {
                // if the combined bounds of the two shapes cannot occlude, then neither can the merged
                final AABB bounds1 = shape1.bounds();
                final AABB bounds2 = shape2.bounds();

                final double minX = Math.min(bounds1.minX, bounds2.minX);
                final double minY = Math.min(bounds1.minY, bounds2.minY);
                final double minZ = Math.min(bounds1.minZ, bounds2.minZ);

                final double maxX = Math.max(bounds1.maxX, bounds2.maxX);
                final double maxY = Math.max(bounds1.maxY, bounds2.maxY);
                final double maxZ = Math.max(bounds1.maxZ, bounds2.maxZ);

                return (minX <= ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON && maxX >= (1 - ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON)) &&
                    (minY <= ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON && maxY >= (1 - ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON)) &&
                    (minZ <= ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON && maxZ >= (1 - ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON));
            }
            // Paper end - optimise collisions

        """);
        source.insert("before Shapes/create(double, double, double, double, double, double)/minus", "        // Paper start - optimise collisions\n");
        source.replace("before Shapes/create(double, double, double, double, double, double)/xBits", "after Shapes/create(double, double, double, double, double, double)/conditional_or", """
                    final int bitsX = findBits(minX, maxX);
                    final int bitsY = findBits(minY, maxY);
                    final int bitsZ = findBits(minZ, maxZ);
                    if (bitsX >= 0 && bitsY >= 0 && bitsZ >= 0) {
                        if (bitsX == 0 && bitsY == 0 && bitsZ == 0) {
                            return BLOCK;
                        } else {
                            final int sizeX = 1 << bitsX;
                            final int sizeY = 1 << bitsY;
                            final int sizeZ = 1 << bitsZ;
                            final BitSetDiscreteVoxelShape shape = BitSetDiscreteVoxelShape.withFilledBounds(
                                sizeX, sizeY, sizeZ,
                                (int)Math.round(minX * (double)sizeX), (int)Math.round(minY * (double)sizeY), (int)Math.round(minZ * (double)sizeZ),
                                (int)Math.round(maxX * (double)sizeX), (int)Math.round(maxY * (double)sizeY), (int)Math.round(maxZ * (double)sizeZ)
                            );
                            return new ArrayVoxelShape(
                                shape,
                                PARTS_BY_BITS[bitsX],
                                PARTS_BY_BITS[bitsY],
                                PARTS_BY_BITS[bitsZ]
                            );
                        }
                    } else {
        """);
        source.replace("after Shapes/create(double, double, double, double, double, double)/use BLOCK", "after Shapes/create(double, double, double, double, double, double)/call wrap [3/3]", """
                            minX == 0.0 && maxX == 1.0 ? ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.ZERO_ONE : DoubleArrayList.wrap(new double[] { minX, maxX }),
                            minY == 0.0 && maxY == 1.0 ? ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.ZERO_ONE : DoubleArrayList.wrap(new double[] { minY, maxY }),
                            minZ == 0.0 && maxZ == 1.0 ? ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.ZERO_ONE : DoubleArrayList.wrap(new double[] { minZ, maxZ })
        """);
        source.replace("after Shapes/create(double, double, double, double, double, double)/if [2/3]", "after Shapes/create(double, double, double, double, double, double)/new CubeVoxelShape", "");
        source.replace("Shapes/create(double, double, double, double, double, double)/call empty", "            return EMPTY;\n");
        source.insert("tail Shapes/create(double, double, double, double, double, double)", "        // Paper end - optimise collisions\n");
        source.replace("before Shapes/or(VoxelShape, VoxelShape[])", "after Shapes/joinUnoptimized(VoxelShape, VoxelShape, BooleanOp)/call pauseInIde", """
            // Paper start - optimise collisions
            public static VoxelShape or(final VoxelShape shape1, final VoxelShape... others) {
                int size = others.length;
                if (size == 0) {
                    return shape1;
        """);
        source.replace("before Shapes/joinUnoptimized(VoxelShape, VoxelShape, BooleanOp)/equal_to", "after Shapes/joinUnoptimized(VoxelShape, VoxelShape, BooleanOp)/call apply [2/4]", """
                // reduce complexity of joins by splitting the merges

                // add extra slot for first shape
                ++size;
                final VoxelShape[] tmp = Arrays.copyOf(others, size);
                // insert first shape
                tmp[size - 1] = shape1;

                while (size > 1) {
                    int newSize = 0;
                    for (int i = 0; i < size; i += 2) {
                        final int next = i + 1;
                        if (next >= size) {
                            // nothing to merge with, so leave it for next iteration
                            tmp[newSize++] = tmp[i];
                            break;
                        } else {
                            // merge with adjacent
                            final VoxelShape first = tmp[i];
                            final VoxelShape second = tmp[next];

                            tmp[newSize++] = Shapes.joinUnoptimized(first, second, BooleanOp.OR);
                        }
                    }
                    size = newSize;
        """);
        source.replace("before Shapes/joinUnoptimized(VoxelShape, VoxelShape, BooleanOp)/firstOnlyMatters", "after Shapes/joinUnoptimized(VoxelShape, VoxelShape, BooleanOp)/if [3/4]", """
                return tmp[0].optimize();
                // Paper end - optimise collisions
            }
        """);
        source.replace("Shapes/joinUnoptimized(VoxelShape, VoxelShape, BooleanOp)/if [4/4]", """
            public static VoxelShape join(final VoxelShape first, final VoxelShape second, final BooleanOp op) {
                return ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.joinOptimized(first, second, op); // Paper - optimise collisions
            }
        """);
        source.replace("before Shapes/joinUnoptimized(VoxelShape, VoxelShape, BooleanOp)/xMerger", "after Shapes/joinUnoptimized(VoxelShape, VoxelShape, BooleanOp)/call getList", """
            public static VoxelShape joinUnoptimized(final VoxelShape first, final VoxelShape second, final BooleanOp op) {
                return ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.joinUnoptimized(first, second, op); // Paper - optimise collisions
        """);
        source.replace("after Shapes/joinIsNotEmpty(VoxelShape, VoxelShape, BooleanOp)/op", "tail Shapes/joinIsNotEmpty(VoxelShape, VoxelShape, BooleanOp)", """
                return ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isJoinNonEmpty(first, second, op); // Paper - optimise collisions
        """);
        source.replace("before Shapes/blockOccludes(VoxelShape, VoxelShape, Direction)", "after Shapes/blockOccludes(VoxelShape, VoxelShape, Direction)/call block", """
            // Paper start - optimise collisions
            public static boolean blockOccludes(final VoxelShape first, final VoxelShape second, final Direction direction) {
                if (first == BLOCK & second == BLOCK) {
        """);
        source.replace("Shapes/blockOccludes(VoxelShape, VoxelShape, Direction)/call isEmpty", """
                if (first.isEmpty() | second.isEmpty()) {
                    return false;
                }

                // we optimise getOpposite, so we can use it
                // secondly, use our cache to retrieve sliced shape
                final VoxelShape newFirst = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)first).moonrise$getFaceShapeClamped(direction);
                if (newFirst.isEmpty()) {
                    return false;
                }
                final VoxelShape newSecond = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)second).moonrise$getFaceShapeClamped(direction.getOpposite());
                if (newSecond.isEmpty()) {
        """);
        source.replace("before Shapes/blockOccludes(VoxelShape, VoxelShape, Direction)/call getAxis", "after Shapes/blockOccludes(VoxelShape, VoxelShape, Direction)/call getSize", """
                return !joinIsNotEmpty(newFirst, newSecond, BooleanOp.ONLY_FIRST);
                // Paper end - optimise collisions
        """);
        source.replace("before Shapes/mergedFaceOccludes(VoxelShape, VoxelShape, Direction)", "after Shapes/mergedFaceOccludes(VoxelShape, VoxelShape, Direction)/if [2/3]", """
            // Paper start - optimise collisions
            public static boolean mergedFaceOccludes(final VoxelShape first, final VoxelShape second, final Direction direction) {
                // see if any of the shapes on their own occludes, only if cached
                if (((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)first).moonrise$occludesFullBlockIfCached() || ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)second).moonrise$occludesFullBlockIfCached()) {
                    return true;
                }
        """);
        source.replace("Shapes/mergedFaceOccludes(VoxelShape, VoxelShape, Direction)/if [3/3]", """
                if (first.isEmpty() & second.isEmpty()) {
                    return false;
                }
        """);
        source.replace("before Shapes/mergedFaceOccludes(VoxelShape, VoxelShape, Direction)/call joinIsNotEmpty", "before Shapes/mergedFaceOccludes(VoxelShape, VoxelShape, Direction)/boolean_literal", """
                // we optimise getOpposite, so we can use it
                // secondly, use our cache to retrieve sliced shape
                final VoxelShape newFirst = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)first).moonrise$getFaceShapeClamped(direction);
                final VoxelShape newSecond = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)second).moonrise$getFaceShapeClamped(direction.getOpposite());

                // see if any of the shapes on their own occludes, only if cached
                if (((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)newFirst).moonrise$occludesFullBlockIfCached() || ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)newSecond).moonrise$occludesFullBlockIfCached()) {
        """);
        source.insert("tail Shapes/mergedFaceOccludes(VoxelShape, VoxelShape, Direction)", """

                final boolean firstEmpty = newFirst.isEmpty();
                final boolean secondEmpty = newSecond.isEmpty();

                if (firstEmpty & secondEmpty) {
                    return false;
                }

                if (firstEmpty | secondEmpty) {
                    return secondEmpty ? ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)newFirst).moonrise$occludesFullBlock() : ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)newSecond).moonrise$occludesFullBlock();
                }

                if (newFirst == newSecond) {
                    return ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)newFirst).moonrise$occludesFullBlock();
                }

                return mergedMayOccludeBlock(newFirst, newSecond) && ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)newFirst).moonrise$orUnoptimized(newSecond)).moonrise$occludesFullBlock();
        """);
        source.insert("after Shapes/mergedFaceOccludes(VoxelShape, VoxelShape, Direction)", """
            // Paper end - optimise collisions

            // Paper start - optimise collisions
            public static boolean faceShapeOccludes(final VoxelShape shape1, final VoxelShape shape2) {
                if (((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape1).moonrise$occludesFullBlockIfCached() || ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape2).moonrise$occludesFullBlockIfCached()) {
                    return true;
                }

                final boolean s1Empty = shape1.isEmpty();
                final boolean s2Empty = shape2.isEmpty();
                if (s1Empty & s2Empty) {
                    return false;
                }
        """);
        source.replace("before Shapes/faceShapeOccludes(VoxelShape, VoxelShape)", "after Shapes/faceShapeOccludes(VoxelShape, VoxelShape)/call isEmpty", """
                if (s1Empty | s2Empty) {
                    return s2Empty ? ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape1).moonrise$occludesFullBlock() : ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape2).moonrise$occludesFullBlock();
                }

                if (shape1 == shape2) {
                    return ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape1).moonrise$occludesFullBlock();
                }

                return mergedMayOccludeBlock(shape1, shape2) && ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape1).moonrise$orUnoptimized(shape2)).moonrise$occludesFullBlock();
                // Paper end - optimise collisions
        """);
        source.replace("Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)/use IndexMerger", """
            private static IndexMerger createIndexMerger( // Paper - private
                final int cost, final DoubleList first, final DoubleList second, final boolean firstOnlyMatters, final boolean secondOnlyMatters
            ) {
                // Paper start - fast track the most common scenario
                // first is usually a DoubleArrayList with Infinite head/tails that falls to the final else clause
                // This is actually the most common path, so jump to it straight away
                if (first.getDouble(0) == Double.NEGATIVE_INFINITY && first.getDouble(first.size() - 1) == Double.POSITIVE_INFINITY) {
                    return new IndirectMerger(first, second, firstOnlyMatters, secondOnlyMatters);
                }
                // Split out rest to hopefully inline the above
                return lessCommonMerge(cost, first, second, firstOnlyMatters, secondOnlyMatters);
            }

            private static IndexMerger lessCommonMerge(
        """);
        source.insert("before Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)/firstSize", """
                // Paper end - fast track the most common scenario
        """);
        source.insert("before Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)/instance_of", """
                // Paper note - Rewrite below as optimized order if instead of nasty ternary
        """);
        source.replace("Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)/call getDouble [1/2]", """
                // Paper start - Identical happens more often than Disjoint
                if (firstSize == secondSize && Objects.equals(first, second)) {
                    if (first instanceof IdenticalMerger firstMerger) {
                        return firstMerger;
                    } else if (second instanceof IdenticalMerger secondMerger) {
                        return secondMerger;
                    }
                    return new IdenticalMerger(first);
                } else if (first.getDouble(firstSize) < second.getDouble(0) - 1.0E-7) {
                    // Paper end - Identical happens more often than Disjoint
        """);
        source.replace("Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)/conditional_expression", """
                    return new IndirectMerger(first, second, firstOnlyMatters, secondOnlyMatters); // Paper - Identical happens more often than Disjoint
        """);
    }
}
