package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArrayVoxelShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)", "after ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)/shape", """
            public ArrayVoxelShape(DiscreteVoxelShape shape, DoubleList xPoints, DoubleList yPoints, DoubleList zPoints) { // Paper - optimise collisions - public
        """);
        source.insert("tail ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)", """
                ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)this).moonrise$initCache(); // Paper - optimise collisions
        """);
    }
}
