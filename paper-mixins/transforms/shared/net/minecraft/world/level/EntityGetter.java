package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityGetter/modifiers", """
        public interface EntityGetter extends ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemEntityGetter { // Paper - rewrite chunk system
        """);
        source.insert("before EntityGetter/isUnobstructed(Entity, VoxelShape)", """
            // Paper start - rewrite chunk system
            @Override
            default List<Entity> moonrise$getHardCollidingEntities(final Entity entity, final AABB box, final Predicate<? super Entity> predicate) {
                return this.getEntities(entity, box, predicate);
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("before EntityGetter/isUnobstructed(Entity, VoxelShape)/call bounds", "after EntityGetter/isUnobstructed(Entity, VoxelShape)/return [2/3]", """
                // Paper start - optimise collisions
                final AABB singleAABB = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape).moonrise$getSingleAABBRepresentation();
                final List<Entity> entities = this.getEntities(
                    source,
                    singleAABB == null ? shape.bounds() : singleAABB.inflate(-ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON, -ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON, -ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON)
                );

                for (int i = 0, len = entities.size(); i < len; ++i) {
                    final Entity otherEntity = entities.get(i);

                    if (otherEntity.isRemoved() || !otherEntity.blocksBuilding || (source != null && otherEntity.isPassengerOfSameVehicle(source))) {
                        continue;
        """);
        source.insert("after EntityGetter/isUnobstructed(Entity, VoxelShape)/if [2/2]", """

                    if (singleAABB == null) {
                        final AABB entityBB = otherEntity.getBoundingBox();
                        if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isEmpty(entityBB) || !ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.voxelShapeIntersectNoEmpty(shape, entityBB)) {
                            continue;
                        }
                    }

                    return false;
        """);
        source.insert("after EntityGetter/isUnobstructed(Entity, VoxelShape)/enhanced_for_loop", "        // Paper end - optimise collisions\n");
        source.replace("before EntityGetter/getEntityCollisions(Entity, AABB)", "after EntityGetter/getEntityCollisions(Entity, AABB)/call of [1/2]", """
            default List<VoxelShape> getEntityCollisions(final @Nullable Entity source, AABB testArea) { // Paper - optimise collisions - remove final
                // Paper start - optimise collisions
                // first behavior change is to correctly check for empty AABB
                if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isEmpty(testArea)) {
                    // reduce indirection by always returning type with same class
                    return new java.util.ArrayList<>();
        """);
        source.replace("before EntityGetter/getEntityCollisions(Entity, AABB)/call and", "after EntityGetter/getEntityCollisions(Entity, AABB)/call of [2/2]", """
                // to comply with vanilla intersection rules, expand by -epsilon so that we only get stuff we definitely collide with.
                // Vanilla for hard collisions has this backwards, and they expand by +epsilon but this causes terrible problems
                // specifically with boat collisions.
                testArea = testArea.inflate(-ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON, -ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON, -ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON);

                final List<Entity> entities;
                if (source != null && ((ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity)source).moonrise$isHardColliding()) {
                    entities = this.getEntities(source, testArea, null);
                } else {
                    entities = ((ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemEntityGetter)this).moonrise$getHardCollidingEntities(source, testArea, null);
        """);
        source.replace("EntityGetter/getEntityCollisions(Entity, AABB)/call size", """
                final List<VoxelShape> ret = new java.util.ArrayList<>(Math.min(25, entities.size()));
        """);
        source.replace("before EntityGetter/getEntityCollisions(Entity, AABB)/entity", "after EntityGetter/getEntityCollisions(Entity, AABB)/call add", """
                for (int i = 0, len = entities.size(); i < len; ++i) {
                    final Entity otherEntity = entities.get(i);

                    if (otherEntity.isSpectator()) {
                        continue;
                    }

                    if ((source == null && otherEntity.canBeCollidedWith(source)) || (source != null && source.canCollideWith(otherEntity))) {
                        ret.add(Shapes.create(otherEntity.getBoundingBox()));
                    }
        """);
        source.replace("EntityGetter/getEntityCollisions(Entity, AABB)/call build", """
                return ret;
                // Paper end - optimise collisions
        """);
        source.insert("before EntityGetter/getNearestPlayer(double, double, double, double, Predicate<Entity>)", """
            // Paper start - Affects Spawning API
            default @Nullable Player findNearbyPlayer(Entity entity, double range, @Nullable Predicate<Entity> predicate) {
                return this.getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), range, predicate);
            }
            // Paper end - Affects Spawning API

        """);
        source.insert("before EntityGetter/getNearestPlayer(Entity, double)", """
            // Paper start
            default List<org.bukkit.entity.HumanEntity> findNearbyBukkitPlayers(double x, double y, double z, double range, @Nullable Predicate<Entity> predicate) {
                ImmutableList.Builder<org.bukkit.entity.HumanEntity> players = ImmutableList.builder();

                for (Player player : this.players()) {
                    if (predicate == null || predicate.test(player)) {
                        double dist = player.distanceToSqr(x, y, z);

                        if (range < 0.0 || dist < range * range) {
                            players.add(player.getBukkitEntity());
                        }
                    }
                }

                return players.build();
            }
            // Paper end

        """);
        source.insert("before EntityGetter/hasNearbyAlivePlayer(double, double, double, double)", """
            // Paper start - Affects Spawning API
            default @Nullable Player getNearestPlayerThatAffectsSpawning(double x, double y, double z, double maxDist, boolean filterOutCreative) {
                Predicate<Entity> predicate = filterOutCreative ? EntitySelector.NO_CREATIVE_OR_SPECTATOR : EntitySelector.NO_SPECTATORS;
                return this.getNearestPlayer(x, y, z, maxDist, predicate.and(entity -> ((Player) entity).affectsSpawning));
            }

            default boolean hasNearbyAlivePlayerThatAffectsSpawning(double x, double y, double z, double range) {
                for (Player player : this.players()) {
                    if (EntitySelector.PLAYER_AFFECTS_SPAWNING.test(player)) { // combines NO_SPECTATORS and LIVING_ENTITY_STILL_ALIVE with an "affects spawning" check
                        double playerDist = player.distanceToSqr(x, y, z);
                        if (range < 0.0 || playerDist < range * range) {
                            return true;
                        }
                    }
                }
                return false;
            }
            // Paper end - Affects Spawning API

        """);
        source.insert("after EntityGetter/getPlayerByUUID(UUID)", """

            // Paper start - check global player list where appropriate
            @Nullable
            default Player getGlobalPlayerByUUID(UUID uuid) {
                return this.getPlayerByUUID(uuid);
            }
            // Paper end - check global player list where appropriate
        """);
    }
}
