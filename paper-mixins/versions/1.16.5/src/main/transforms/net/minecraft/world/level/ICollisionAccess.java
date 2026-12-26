package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ICollisionAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ICollisionAccess/b(Entity, AxisAlignedBB, Predicate<Entity>)", """
                try { if (entity != null) entity.collisionLoadChunks = true; // Paper
        """);
        source.insert("tail ICollisionAccess/b(Entity, AxisAlignedBB, Predicate<Entity>)", """
                } finally { if (entity != null) entity.collisionLoadChunks = false; } // Paper
        """);
    }
}
