package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BitSetDiscreteVoxelShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BitSetDiscreteVoxelShape", "after BitSetDiscreteVoxelShape/zMax", """
            public final BitSet storage; // Paper - optimise collisions - public
            public int xMin; // Paper - optimise collisions - public
            public int yMin; // Paper - optimise collisions - public
            public int zMin; // Paper - optimise collisions - public
            public int xMax; // Paper - optimise collisions - public
            public int yMax; // Paper - optimise collisions - public
            public int zMax; // Paper - optimise collisions - public
        """);
        source.replace(
            //? if >= 1.21.4 {
            "before BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)", "after BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/use shape",
            //?} else {
            /*"before BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)", "after BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/use voxelSet",
            *///?}
            """
            // Paper start - optimise collisions
            public static void forAllBoxes(final DiscreteVoxelShape shape, final DiscreteVoxelShape.IntLineConsumer consumer, final boolean mergeAdjacent) {
                // Paper - remove debug
                // called with the shape of a VoxelShape, so we can expect the cache to exist
                final ca.spottedleaf.moonrise.patches.collisions.shape.CachedShapeData cache = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionDiscreteVoxelShape) shape).moonrise$getOrCreateCachedShapeData();
        """);
        source.replace(
            //? if >= 1.21.4 {
            "before BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/i", "after BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/i2",
            //?} else {
            /*"before BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/i", "after BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/k",
            *///?}
            """
                final int sizeX = cache.sizeX();
                final int sizeY = cache.sizeY();
                final int sizeZ = cache.sizeZ();
        """);
        source.replace(
            //? if >= 1.21.4 {
            "before BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/i3", "after BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/plus [1/6]",
            //?} else {
            /*"before BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/l", "after BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/plus [1/6]",
            *///?}
            """
                int indexX;
                int indexY = 0;
                int indexZ;

                int incY = sizeZ;
                int incX = sizeZ * sizeY;

                long[] bitset = cache.voxelSet();

                // index = z + y*size_z + x*(size_z*size_y)

                if (!mergeAdjacent) {
                    // due to the odd selection of loop order (which does affect behavior, unfortunately) we can't simply
                    // increment an index in the Z loop, and have to perform this trash (keeping track of 3 counters) to avoid
                    // the multiplication
                    for (int y = 0; y < sizeY; ++y, indexY += incY) {
                        indexX = indexY;
                        for (int x = 0; x < sizeX; ++x, indexX += incX) {
                            indexZ = indexX;
                            for (int z = 0; z < sizeZ; ++z, ++indexZ) {
                                if ((bitset[indexZ >>> 6] & (1L << indexZ)) != 0L) {
                                    consumer.consume(x, y, z, x + 1, y + 1, z + 1);
                                }
                            }
                        }
                    }
                } else {
                    // same notes about loop order as the above
                    // this branch is actually important to optimise, as it affects uncached toAabbs() (which affects optimize())

                    // only clone when we may write to it
                    bitset = ca.spottedleaf.moonrise.common.util.MixinWorkarounds.clone(bitset);

                    for (int y = 0; y < sizeY; ++y, indexY += incY) {
                        indexX = indexY;
                        for (int x = 0; x < sizeX; ++x, indexX += incX) {
                            for (int zIdx = indexX, endIndex = indexX + sizeZ; zIdx < endIndex; ) {
                                final int firstSetZ = ca.spottedleaf.moonrise.common.util.FlatBitsetUtil.firstSet(bitset, zIdx, endIndex);

                                if (firstSetZ == -1) {
                                    break;
        """);
        source.replace(
            //? if >= 1.21.4 {
            "before BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/not_equal_to", "after BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/use i4 [3/6]",
            //?} else {
            /*"before BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/not_equal_to", "after BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/use m [3/6]",
            *///?}
            """

                                int lastSetZ = ca.spottedleaf.moonrise.common.util.FlatBitsetUtil.firstClear(bitset, firstSetZ, endIndex);
                                if (lastSetZ == -1) {
                                    lastSetZ = endIndex;
        """);
        source.replace("before BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/call isXZRectangleFull", "after BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/plus [5/6]", """
                                ca.spottedleaf.moonrise.common.util.FlatBitsetUtil.clearRange(bitset, firstSetZ, lastSetZ);

                                // try to merge neighbouring on the X axis
                                int endX = x + 1; // exclusive
                                for (int neighbourIdxStart = firstSetZ + incX, neighbourIdxEnd = lastSetZ + incX;
                                     endX < sizeX && ca.spottedleaf.moonrise.common.util.FlatBitsetUtil.isRangeSet(bitset, neighbourIdxStart, neighbourIdxEnd);
                                     neighbourIdxStart += incX, neighbourIdxEnd += incX) {

                                    ++endX;
                                    ca.spottedleaf.moonrise.common.util.FlatBitsetUtil.clearRange(bitset, neighbourIdxStart, neighbourIdxEnd);
                                }

                                // try to merge neighbouring on the Y axis

                                int endY; // exclusive
                                int firstSetZY, lastSetZY;
                                y_merge:
                                for (endY = y + 1, firstSetZY = firstSetZ + incY, lastSetZY = lastSetZ + incY; endY < sizeY;
                                     firstSetZY += incY, lastSetZY += incY) {

                                    // test the whole XZ range
                                    for (int testX = x, start = firstSetZY, end = lastSetZY; testX < endX;
                                         ++testX, start += incX, end += incX) {
                                        if (!ca.spottedleaf.moonrise.common.util.FlatBitsetUtil.isRangeSet(bitset, start, end)) {
                                            break y_merge;
                                        }
        """);
        source.replace(
            //? if >= 1.21.4 {
            "BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/use i5 [3/4]",
            //?} else {
            /*"BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/use n [3/4]",
            *///?}
            """
                                    ++endY;

                                    // passed, so we can clear it
                                    for (int testX = x, start = firstSetZY, end = lastSetZY; testX < endX;
                                         ++testX, start += incX, end += incX) {
                                        ca.spottedleaf.moonrise.common.util.FlatBitsetUtil.clearRange(bitset, start, end);
                                    }
        """);
        source.replace("before BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/plus [6/6]", "tail BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)/block [9/12]", """
                                consumer.consume(x, y, firstSetZ - indexX, endX, endY, lastSetZ - indexX);
                                zIdx = lastSetZ;
        """);
        source.insert("after BitSetDiscreteVoxelShape/forAllBoxes(DiscreteVoxelShape, DiscreteVoxelShape.IntLineConsumer, boolean)", """
            // Paper end - optimise collisions
        """);
    }
}
