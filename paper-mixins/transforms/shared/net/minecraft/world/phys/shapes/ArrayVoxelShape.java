package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArrayVoxelShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)/xs", """
            public ArrayVoxelShape(final DiscreteVoxelShape shape, final DoubleList xs, final DoubleList ys, final DoubleList zs) { // Paper - optimise collisions - public
        """);
        source.insert("after ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)/if", """
                ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)this).moonrise$initCache(); // Paper - optimise collisions
        """);
    }
}
