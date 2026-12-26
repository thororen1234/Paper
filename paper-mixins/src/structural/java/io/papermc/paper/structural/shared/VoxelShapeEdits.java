package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class VoxelShapeEdits {

    private VoxelShapeEdits() {
    }

    public static void optimizeCollisions(final Source source) {
        source.replace("head VoxelShape/optimize()", "tail VoxelShape/optimize()", """
                // Paper start - optimise collisions
                if (this.isEmpty) {
                    return Shapes.empty();
                }

                if (this.singleAABBRepresentation != null) {
                    // note: the isFullBlock() is fuzzy, and Shapes.create() is also fuzzy which would return block()
                    return this.moonrise$isFullBlock() ? Shapes.block() : (VoxelShape)(Object)this;
                }

                final List<AABB> aabbs = this.toAabbs();

                if (aabbs.isEmpty()) {
                    // We are a SliceShape, which does not properly fill isEmpty for every case
                    return Shapes.empty();
                }

                if (aabbs.size() == 1) {
                    final AABB singleAABB = aabbs.get(0);
                    final VoxelShape ret = Shapes.create(singleAABB);

                    // forward AABB cache
                    if (((VoxelShape)(Object)ret).cachedToAABBs == null) {
                        ((VoxelShape)(Object)ret).cachedToAABBs = this.cachedToAABBs;
                    }

                    return ret;
                } else {
                    // reduce complexity of joins by splitting the merges (old complexity: n^2, new: nlogn)

                    // set up flat array so that this merge is done in-place
                    final VoxelShape[] tmp = new VoxelShape[aabbs.size()];

                    // initialise as unmerged
                    for (int i = 0, len = aabbs.size(); i < len; ++i) {
                        tmp[i] = Shapes.create(aabbs.get(i));
                    }

                    int size = aabbs.size();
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
                    }

                    final VoxelShape ret = tmp[0];

                    // forward AABB cache
                    if (((VoxelShape)(Object)ret).cachedToAABBs == null) {
                        ((VoxelShape)(Object)ret).cachedToAABBs = this.cachedToAABBs;
                    }

                    return ret;
                }
                // Paper end - optimise collisions
        """);
    }
}
