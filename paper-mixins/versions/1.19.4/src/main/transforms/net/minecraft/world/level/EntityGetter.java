package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EntityGetter", """

            // Paper start
            List<Entity> getHardCollidingEntities(Entity except, AABB box, Predicate<? super Entity> predicate);

            void getEntities(Entity except, AABB box, Predicate<? super Entity> predicate, List<Entity> into);

            void getHardCollidingEntities(Entity except, AABB box, Predicate<? super Entity> predicate, List<Entity> into);

            <T> void getEntitiesByClass(Class<? extends T> clazz, Entity except, final AABB box, List<? super T> into,
                                        Predicate<? super T> predicate);
            // Paper end

        """);
        source.replace("after EntityGetter/isUnobstructed(Entity, VoxelShape)/entity", "after EntityGetter/isUnobstructed(Entity, VoxelShape)/equal_to", """
                        if (!entity.isRemoved() && entity.blocksBuilding && (except == null || !entity.isPassengerOfSameVehicle(except)) && shape.intersects(entity.getBoundingBox())) { // Paper
        """);
        source.replace("EntityGetter/getEntityCollisions(Entity, AABB)/list", """
                    List<Entity> list = this.getEntities(entity, box.inflate(-1.0E-7D), predicate); // Paper - needs to be negated, or else we get things we don't collide with
        """);
        source.insert("before EntityGetter/getNearestPlayer(double, double, double, double, Predicate<Entity>)", """
            // Paper start
            default @Nullable Player findNearbyPlayer(Entity entity, double maxDistance, @Nullable Predicate<Entity> predicate) {
                return this.getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), maxDistance, predicate);
            }
            // Paper end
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
        source.insert("after EntityGetter/getNearestPlayer(double, double, double, double, boolean)", """

            // Paper start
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
            // Paper end
        """);
        source.insert("tail EntityGetter", """

            // Paper start
            @Nullable
            default Player getGlobalPlayerByUUID(UUID uuid) {
                return this.getPlayerByUUID(uuid);
            }
            // Paper end
        """);
    }
}
