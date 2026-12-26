package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Shapes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Shapes/block", "tail Shapes/block", """
                // Paper start - optimise collisions - force arrayvoxelshape
                final DiscreteVoxelShape shape = new BitSetDiscreteVoxelShape(1, 1, 1);
                shape.fill(0, 0, 0);

                return new ArrayVoxelShape(
                    shape,
                    io.papermc.paper.util.CollisionUtil.ZERO_ONE, io.papermc.paper.util.CollisionUtil.ZERO_ONE, io.papermc.paper.util.CollisionUtil.ZERO_ONE
                );
                // Paper end - optimise collisions - force arrayvoxelshape
        """);
        source.insert("after Shapes/EMPTY", """

            // Paper start - optimise collisions - force arrayvoxelshape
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
            // Paper end - optimise collisions - force arrayvoxelshape
        """);
        source.replace("before Shapes/create(double, double, double, double, double, double)/i", "after Shapes/create(double, double, double, double, double, double)/conditional_or", """
                    // Paper start - optimise collisions
                    // force ArrayVoxelShape in every case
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
        source.replace("before Shapes/create(double, double, double, double, double, double)/use BLOCK", "after Shapes/create(double, double, double, double, double, double)/call wrap [3/3]", """
                                BLOCK.shape,
                                minX == 0.0 && maxX == 1.0 ? io.papermc.paper.util.CollisionUtil.ZERO_ONE : DoubleArrayList.wrap(new double[] { minX, maxX }),
                                minY == 0.0 && maxY == 1.0 ? io.papermc.paper.util.CollisionUtil.ZERO_ONE : DoubleArrayList.wrap(new double[] { minY, maxY }),
                                minZ == 0.0 && maxZ == 1.0 ? io.papermc.paper.util.CollisionUtil.ZERO_ONE : DoubleArrayList.wrap(new double[] { minZ, maxZ })
        """);
        source.replace("before Shapes/create(double, double, double, double, double, double)/equal_to", "after Shapes/create(double, double, double, double, double, double)/new CubeVoxelShape", "");
        source.insert("after Shapes/create(double, double, double, double, double, double)/if [2/2]", """
                    // Paper end - optimise collisions
        """);
        source.replace("head Shapes/or(VoxelShape, VoxelShape[])", "tail Shapes/or(VoxelShape, VoxelShape[])", """
                // Paper start - optimise collisions
                int size = others.length;
                if (size == 0) {
                    return first;
                }

                // reduce complexity of joins by splitting the merges

                // add extra slot for first shape
                ++size;
                final VoxelShape[] tmp = Arrays.copyOf(others, size);
                // insert first shape
                tmp[size - 1] = first;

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
                            final VoxelShape one = tmp[i];
                            final VoxelShape second = tmp[next];

                            tmp[newSize++] = Shapes.or(one, second);
                        }
                    }
                    size = newSize;
                }

                return tmp[0];
                // Paper end - optimise collisions
        """);
        source.replace("head Shapes/join(VoxelShape, VoxelShape, BooleanOp)", "tail Shapes/join(VoxelShape, VoxelShape, BooleanOp)", """
                return io.papermc.paper.util.CollisionUtil.joinOptimized(first, second, function); // Paper - optimise collisions
        """);
        source.replace("head Shapes/joinUnoptimized(VoxelShape, VoxelShape, BooleanOp)", "tail Shapes/joinUnoptimized(VoxelShape, VoxelShape, BooleanOp)", """
                return io.papermc.paper.util.CollisionUtil.joinUnoptimized(one, two, function); // Paper - optimise collisions
        """);
        source.replace("head Shapes/joinIsNotEmpty(VoxelShape, VoxelShape, BooleanOp)", "tail Shapes/joinIsNotEmpty(VoxelShape, VoxelShape, BooleanOp)", """
                return io.papermc.paper.util.CollisionUtil.isJoinNonEmpty(shape1, shape2, predicate); // Paper - optimise collisions
        """);
        source.replace("head Shapes/blockOccudes(VoxelShape, VoxelShape, Direction)", "after Shapes/blockOccudes(VoxelShape, VoxelShape, Direction)/call block", """
                // Paper start - optimise collisions
                final boolean firstBlock = shape == BLOCK;
                final boolean secondBlock = neighbor == BLOCK;

                if (firstBlock & secondBlock) {
        """);
        source.replace("Shapes/blockOccudes(VoxelShape, VoxelShape, Direction)/call isEmpty", """
                }

                if (shape.isEmpty() | neighbor.isEmpty()) {
        """);
        source.replace("tail Shapes/blockOccudes(VoxelShape, VoxelShape, Direction)/block [3/4]", "after Shapes/blockOccudes(VoxelShape, VoxelShape, Direction)/minus", "");
        source.insert("tail Shapes/blockOccudes(VoxelShape, VoxelShape, Direction)", """

                // we optimise getOpposite, so we can use it
                // secondly, use our cache to retrieve sliced shape
                final VoxelShape newFirst = shape.getFaceShapeClamped(direction);
                if (newFirst.isEmpty()) {
                    return false;
                }
                final VoxelShape newSecond = neighbor.getFaceShapeClamped(direction.getOpposite());
                if (newSecond.isEmpty()) {
                    return false;
                }

                return !joinIsNotEmpty(newFirst, newSecond, BooleanOp.ONLY_FIRST);
                // Paper end - optimise collisions
        """);
        source.replace("head Shapes/getFaceShape(VoxelShape, Direction)", "tail Shapes/getFaceShape(VoxelShape, Direction)", """
                return shape.getFaceShapeClamped(direction); // Paper - optimise collisions
        """);
        source.insert("before Shapes/mergedFaceOccludes(VoxelShape, VoxelShape, Direction)", """
            // Paper start - optimise collisions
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

                return (minX <= io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON && maxX >= (1 - io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON)) &&
                    (minY <= io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON && maxY >= (1 - io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON)) &&
                    (minZ <= io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON && maxZ >= (1 - io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON));
            }
            // Paper end - optimise collisions

        """);
        source.replace("head Shapes/mergedFaceOccludes(VoxelShape, VoxelShape, Direction)", "before Shapes/mergedFaceOccludes(VoxelShape, VoxelShape, Direction)/boolean_literal", """
                // Paper start - optimise collisions
                // see if any of the shapes on their own occludes, only if cached
                if (one.occludesFullBlockIfCached() || two.occludesFullBlockIfCached()) {
        """);
        source.insert("tail Shapes/mergedFaceOccludes(VoxelShape, VoxelShape, Direction)", """

                if (one.isEmpty() & two.isEmpty()) {
                    return false;
                }

                // we optimise getOpposite, so we can use it
                // secondly, use our cache to retrieve sliced shape
                final VoxelShape newFirst = one.getFaceShapeClamped(direction);
                final VoxelShape newSecond = two.getFaceShapeClamped(direction.getOpposite());

                // see if any of the shapes on their own occludes, only if cached
                if (newFirst.occludesFullBlockIfCached() || newSecond.occludesFullBlockIfCached()) {
                    return true;
                }

                final boolean firstEmpty = newFirst.isEmpty();
                final boolean secondEmpty = newSecond.isEmpty();

                if (firstEmpty & secondEmpty) {
                    return false;
                }

                if (firstEmpty | secondEmpty) {
                    return secondEmpty ? newFirst.occludesFullBlock() : newSecond.occludesFullBlock();
                }

                if (newFirst == newSecond) {
                    return newFirst.occludesFullBlock();
                }

                return mergedMayOccludeBlock(newFirst, newSecond) && newFirst.orUnoptimized(newSecond).occludesFullBlock();
                // Paper end - optimise collisions
        """);
        source.replace("head Shapes/faceShapeOccludes(VoxelShape, VoxelShape)", "tail Shapes/faceShapeOccludes(VoxelShape, VoxelShape)", """
                // Paper start - optimise collisions
                if (one.occludesFullBlockIfCached() || two.occludesFullBlockIfCached()) {
                    return true;
                }

                final boolean s1Empty = one.isEmpty();
                final boolean s2Empty = two.isEmpty();
                if (s1Empty & s2Empty) {
                    return false;
                }

                if (s1Empty | s2Empty) {
                    return s2Empty ? one.occludesFullBlock() : two.occludesFullBlock();
                }

                if (one == two) {
                    return one.occludesFullBlock();
                }

                return mergedMayOccludeBlock(one, two) && (one.orUnoptimized(two)).occludesFullBlock();
                // Paper end - optimise collisions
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
                } else if (first.getDouble(i) < second.getDouble(0) - 1.0E-7) {
        """);
        source.replace("before Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)/equal_to", "after Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)/new IndirectMerger", """
                    return new IndirectMerger(first, second, includeFirst, includeSecond);
        """);
        source.insert("tail Shapes/createIndexMerger(int, DoubleList, DoubleList, boolean, boolean)", """
                // Paper end
        """);
    }
}
