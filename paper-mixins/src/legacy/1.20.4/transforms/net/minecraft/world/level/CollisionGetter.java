package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CollisionGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CollisionGetter/noCollision(AABB)", """
            // Paper start - optimise collisions
            default boolean noCollision(Entity entity, AABB box, boolean loadChunks) {
                return this.noCollision(entity, box);
            }
            // Paper end - optimise collisions

        """);
        source.insert("head CollisionGetter/noCollision(Entity, AABB)", """
                try { if (entity != null) entity.collisionLoadChunks = true; // Paper
        """);
        source.insert("after CollisionGetter/noCollision(Entity, AABB)/enhanced_for_loop", """
                } finally { if (entity != null) entity.collisionLoadChunks = false; } // Paper
        """);
    }
}
