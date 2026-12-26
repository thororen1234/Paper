package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CollisionGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head CollisionGetter/noCollision(Entity, AABB, boolean)", "after CollisionGetter/noCollision(Entity, AABB, boolean)/voxelShape", """
                try { if (entity != null) entity.collisionLoadChunks = true; // Paper
                    for (VoxelShape voxelShape : checkFluid ? this.getBlockAndLiquidCollisions(entity, box) : this.getBlockCollisions(entity, box)) {
        """);
        source.insert("after CollisionGetter/noCollision(Entity, AABB, boolean)/enhanced_for_loop", """
                } finally { if (entity != null) entity.collisionLoadChunks = false; } // Paper
        """);
    }
}
