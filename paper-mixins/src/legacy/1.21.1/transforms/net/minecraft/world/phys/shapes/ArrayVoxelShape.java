package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArrayVoxelShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.4 {
        source.replace("before ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)", "after ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)/xs", """
            public ArrayVoxelShape(DiscreteVoxelShape shape, DoubleList xs, DoubleList ys, DoubleList zs) { // Paper - optimise collisions - public
        """);
        //?} else if >= 1.21.3 {
        /*source.replace("before ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)", "after ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)/shape", """
            public ArrayVoxelShape(DiscreteVoxelShape shape, DoubleList xPoints, DoubleList yPoints, DoubleList zPoints) { // Paper - optimise collisions - public
        """);
        *///?} else {
        /*source.replace("before ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)", "head ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)", """
            public ArrayVoxelShape(DiscreteVoxelShape shape, DoubleList xPoints, DoubleList yPoints, DoubleList zPoints) { // Paper - optimise collisions - public
        """);
        *///?}
        source.insert("tail ArrayVoxelShape/<init>(DiscreteVoxelShape, DoubleList, DoubleList, DoubleList)", """
                ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)this).moonrise$initCache(); // Paper - optimise collisions
        """);
    }
}
