package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VoxelShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head VoxelShape", "after VoxelShape/shape", """
            public final DiscreteVoxelShape shape; // Paper - public
        """);
        source.replace("before VoxelShape/<init>(DiscreteVoxelShape)", "head VoxelShape/<init>(DiscreteVoxelShape)", """
            // Paper start
            public boolean intersects(AABB shape) {
                return Shapes.joinIsNotEmpty(this, new io.papermc.paper.voxel.AABBVoxelShape(shape), BooleanOp.AND);
            }
            // Paper end

            protected VoxelShape(DiscreteVoxelShape voxels) { // Paper - protected
        """);
        source.replace("before VoxelShape/calculateFace(Direction)", "head VoxelShape/calculateFace(Direction)", """
            protected VoxelShape calculateFace(Direction direction) { // Paper
        """);
    }
}
