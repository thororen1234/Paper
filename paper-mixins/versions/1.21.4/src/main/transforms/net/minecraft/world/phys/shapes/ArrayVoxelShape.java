package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArrayVoxelShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)", "after ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)/xs", """
            public ArrayVoxelShape(DiscreteVoxelShape shape, DoubleList xs, DoubleList ys, DoubleList zs) { // Paper - optimise collisions - public
        """);
        source.insert("tail ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)", """
                ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)this).moonrise$initCache(); // Paper - optimise collisions
        """);
    }
}
