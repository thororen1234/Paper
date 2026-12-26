package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CollisionGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CollisionGetter/noCollision(AABB)", """
            // Paper start - optimise collisions
            default boolean noCollision(Entity entity, AABB box, Predicate<Entity> filter, boolean loadChunks) {
                return !io.papermc.paper.util.CollisionUtil.getCollisionsForBlocksOrWorldBorder(this, entity, box, null, loadChunks, false, entity != null, true, null)
                    && !io.papermc.paper.util.CollisionUtil.getEntityHardCollisions(this, entity, box, null, true, filter);
            }
            // Paper end - optimise collisions

        """);
        source.replace("head CollisionGetter/noCollision(AABB)", "tail CollisionGetter/noCollision(AABB)", """
                // Paper start - optimise collisions
                return !io.papermc.paper.util.CollisionUtil.getCollisionsForBlocksOrWorldBorder(this, null, box, null, false, false, false, true, null)
                    && !io.papermc.paper.util.CollisionUtil.getEntityHardCollisions(this, null, box, null, true, null);
                // Paper end - optimise collisions
        """);
        source.replace("head CollisionGetter/noCollision(Entity)", "tail CollisionGetter/noCollision(Entity)", """
                // Paper start - optimise collisions
                AABB box = entity.getBoundingBox();
                return !io.papermc.paper.util.CollisionUtil.getCollisionsForBlocksOrWorldBorder(this, entity, box, null, false, false, entity != null, true, null)
                    && !io.papermc.paper.util.CollisionUtil.getEntityHardCollisions(this, entity, box, null, true, null);
                // Paper end - optimise collisions
        """);
        source.replace("head CollisionGetter/noCollision(Entity, AABB)", "tail CollisionGetter/noCollision(Entity, AABB)", """
                // Paper start - optimise collisions
                return !io.papermc.paper.util.CollisionUtil.getCollisionsForBlocksOrWorldBorder(this, entity, box, null, false, false, entity != null, true, null)
                    && !io.papermc.paper.util.CollisionUtil.getEntityHardCollisions(this, entity, box, null, true, null);
                // Paper end - optimise collisions
        """);
        source.replace("head CollisionGetter/noCollision(Entity, AABB, Predicate<Entity>)", "tail CollisionGetter/noCollision(Entity, AABB, Predicate<Entity>)", """
                // Paper start - optimise collisions
                return !io.papermc.paper.util.CollisionUtil.getCollisionsForBlocksOrWorldBorder(this, entity, box, null, false, false, entity != null, true, null)
                    && !io.papermc.paper.util.CollisionUtil.getEntityHardCollisions(this, entity, box, null, true, filter);
                // Paper end - optimise collisions
        """);
    }
}
