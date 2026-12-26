package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SliceShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SliceShape/<init>(VoxelShape, Direction.Axis, int)/access axis", """
                ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)this).moonrise$initCache(); // Paper - optimise collisions
        """);
    }
}
