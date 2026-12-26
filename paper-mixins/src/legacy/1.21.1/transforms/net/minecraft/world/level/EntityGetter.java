package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before EntityGetter", "after EntityGetter/modifiers",
            //?} else {
            /*"before EntityGetter", "head EntityGetter",
            *///?}
            """
        public interface EntityGetter extends ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemEntityGetter { // Paper - rewrite chunk system
        """);
        source.replace("before EntityGetter/isUnobstructed(Entity, VoxelShape)", "tail EntityGetter/isUnobstructed(Entity, VoxelShape)/block [5/5]", """
            // Paper start - rewrite chunk system
            @Override
            default List<Entity> moonrise$getHardCollidingEntities(final Entity entity, final AABB box, final Predicate<? super Entity> predicate) {
                return this.getEntities(entity, box, predicate);
            }
            // Paper end - rewrite chunk system

            // Paper start - optimise collisions
            default boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxel) {
                if (voxel.isEmpty()) {
                    return false;
                }

                final AABB singleAABB = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)voxel).moonrise$getSingleAABBRepresentation();
                final List<Entity> entities = this.getEntities(
                    entity,
                    singleAABB == null ? voxel.bounds() : singleAABB.inflate(-ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON, -ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON, -ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON)
                );

                for (int i = 0, len = entities.size(); i < len; ++i) {
                    final Entity otherEntity = entities.get(i);

                    if (otherEntity.isRemoved() || !otherEntity.blocksBuilding || (entity != null && otherEntity.isPassengerOfSameVehicle(entity))) {
                        continue;
                    }

                    if (singleAABB == null) {
                        final AABB entityBB = otherEntity.getBoundingBox();
                        if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isEmpty(entityBB) || !ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.voxelShapeIntersectNoEmpty(voxel, entityBB)) {
                            continue;
        """);
        source.replace("before EntityGetter/isUnobstructed(Entity, VoxelShape)/return [3/3]", "tail EntityGetter/isUnobstructed(Entity, VoxelShape)/block [3/5]", """
                    return false;
        """);
        source.insert("tail EntityGetter/isUnobstructed(Entity, VoxelShape)", """

                return true;
                // Paper end - optimise collisions
        """);
        source.replace("head EntityGetter/getEntityCollisions(Entity, AABB)", "tail EntityGetter/getEntityCollisions(Entity, AABB)/block [2/6]", """
                // Paper start - optimise collisions
                // first behavior change is to correctly check for empty AABB
                if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isEmpty(box)) {
                    // reduce indirection by always returning type with same class
                    return new java.util.ArrayList<>();
                }

                // to comply with vanilla intersection rules, expand by -epsilon so that we only get stuff we definitely collide with.
                // Vanilla for hard collisions has this backwards, and they expand by +epsilon but this causes terrible problems
                // specifically with boat collisions.
                box = box.inflate(-ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON, -ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON, -ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON);

                final List<Entity> entities;
                if (entity != null && ((ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity)entity).moonrise$isHardColliding()) {
                    entities = this.getEntities(entity, box, null);
        """);
        //? if >= 1.21.3 {
        source.replace("before EntityGetter/getEntityCollisions(Entity, AABB)/call and", "after EntityGetter/getEntityCollisions(Entity, AABB)/enhanced_for_loop", """
                    entities = ((ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemEntityGetter)this).moonrise$getHardCollidingEntities(entity, box, null);
                }

                final List<VoxelShape> ret = new java.util.ArrayList<>(Math.min(25, entities.size()));
        """);
        //?} else {
        /*source.replace("before EntityGetter/getEntityCollisions(Entity, AABB)/equal_to", "after EntityGetter/getEntityCollisions(Entity, AABB)/builder", """
                    entities = ((ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemEntityGetter)this).moonrise$getHardCollidingEntities(entity, box, null);
                }
        """);
        source.replace("before EntityGetter/getEntityCollisions(Entity, AABB)/entity2", "after EntityGetter/getEntityCollisions(Entity, AABB)/enhanced_for_loop", """
                final List<VoxelShape> ret = new java.util.ArrayList<>(Math.min(25, entities.size()));
        """);
        *///?}
        source.replace("EntityGetter/getEntityCollisions(Entity, AABB)/call build", """
                for (int i = 0, len = entities.size(); i < len; ++i) {
                    final Entity otherEntity = entities.get(i);

                    if (otherEntity.isSpectator()) {
                        continue;
                    }

                    if ((entity == null && otherEntity.canBeCollidedWith()) || (entity != null && entity.canCollideWith(otherEntity))) {
                        ret.add(Shapes.create(otherEntity.getBoundingBox()));
        """);
        source.insert("tail EntityGetter/getEntityCollisions(Entity, AABB)", """

                return ret;
                // Paper end - optimise collisions
        """);
        source.insert("before EntityGetter/getNearestPlayer(double, double, double, double, Predicate<Entity>)", """
            // Paper start - Affects Spawning API
            default @Nullable Player findNearbyPlayer(Entity entity, double maxDistance, @Nullable Predicate<Entity> predicate) {
                return this.getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), maxDistance, predicate);
            }
            // Paper end - Affects Spawning API
        """);
        source.insert("before EntityGetter/getNearestPlayer(Entity, double)", """
            // Paper start
            default List<org.bukkit.entity.HumanEntity> findNearbyBukkitPlayers(double x, double y, double z, double radius, boolean notSpectator) {
                return findNearbyBukkitPlayers(x, y, z, radius, notSpectator ? EntitySelector.NO_SPECTATORS : net.minecraft.world.entity.EntitySelector.NO_CREATIVE_OR_SPECTATOR);
            }

            default List<org.bukkit.entity.HumanEntity> findNearbyBukkitPlayers(double x, double y, double z, double radius, @Nullable Predicate<Entity> predicate) {
                com.google.common.collect.ImmutableList.Builder<org.bukkit.entity.HumanEntity> builder = com.google.common.collect.ImmutableList.builder();

                for (Player human : this.players()) {
                    if (predicate == null || predicate.test(human)) {
                        double distanceSquared = human.distanceToSqr(x, y, z);

                        if (radius < 0.0D || distanceSquared < radius * radius) {
                            builder.add(human.getBukkitEntity());
                        }
                    }
                }

                return builder.build();
            }
            // Paper end

        """);
        //? if >= 1.21.3 {
        source.insert("before EntityGetter/hasNearbyAlivePlayer(double, double, double, double)", """
            // Paper start - Affects Spawning API
            default boolean hasNearbyAlivePlayerThatAffectsSpawning(double x, double y, double z, double range) {
                for (Player player : this.players()) {
                    if (EntitySelector.PLAYER_AFFECTS_SPAWNING.test(player)) { // combines NO_SPECTATORS and LIVING_ENTITY_STILL_ALIVE with an "affects spawning" check
                        double distanceSqr = player.distanceToSqr(x, y, z);
                        if (range < 0.0D || distanceSqr < range * range) {
                            return true;
                        }
                    }
                }
                return false;
            }
            // Paper end - Affects Spawning API

        """);
        //?} else {
        /*source.insert("after EntityGetter/getNearestPlayer(double, double, double, double, boolean)", """

            // Paper start - Affects Spawning API
            default boolean hasNearbyAlivePlayerThatAffectsSpawning(double x, double y, double z, double range) {
                for (Player player : this.players()) {
                    if (EntitySelector.PLAYER_AFFECTS_SPAWNING.test(player)) { // combines NO_SPECTATORS and LIVING_ENTITY_STILL_ALIVE with an "affects spawning" check
                        double distanceSqr = player.distanceToSqr(x, y, z);
                        if (range < 0.0D || distanceSqr < range * range) {
                            return true;
                        }
                    }
                }
                return false;
            }
            // Paper end - Affects Spawning API
        """);
        *///?}
        source.insert("tail EntityGetter", """

            // Paper start - check global player list where appropriate
            @Nullable
            default Player getGlobalPlayerByUUID(UUID uuid) {
                return this.getPlayerByUUID(uuid);
            }
            // Paper end - check global player list where appropriate
        """);
    }
}
