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
        //? if >= 1.18.2 {
        source.replace("after EntityGetter/isUnobstructed(Entity, VoxelShape)/entity", "after EntityGetter/isUnobstructed(Entity, VoxelShape)/equal_to", """
                        if (!entity.isRemoved() && entity.blocksBuilding && (except == null || !entity.isPassengerOfSameVehicle(except)) && shape.intersects(entity.getBoundingBox())) { // Paper
        """);
        source.replace("EntityGetter/getEntityCollisions(Entity, AABB)/list", """
                    List<Entity> list = this.getEntities(entity, box.inflate(-1.0E-7D), predicate); // Paper - needs to be negated, or else we get things we don't collide with
        """);
        //?} else {
        /*source.replace("after EntityGetter/isUnobstructed(Entity, VoxelShape)/entity2", "after EntityGetter/isUnobstructed(Entity, VoxelShape)/equal_to", """
                        if (!entity2.isRemoved() && entity2.blocksBuilding && (entity == null || !entity2.isPassengerOfSameVehicle(entity)) && shape.intersects(entity2.getBoundingBox())) { // Paper
        """);
        source.replace("before EntityGetter/getEntityCollisions(Entity, AABB, Predicate<Entity>)/aABB", "before EntityGetter/getEntityCollisions(Entity, AABB, Predicate<Entity>)/equal_to", """
                    AABB aABB = box.inflate(-1.0E-7D); // Paper - needs to be negated, or else we get things we don't collide with
                    Predicate<Entity> hardCollides = (entityx) -> { // Paper - optimise entity hard collisions
                        if (true || entityx.getBoundingBox().intersects(aABB)) { // Paper - always true
        """);
        source.replace("before EntityGetter/getEntityCollisions(Entity, AABB, Predicate<Entity>)/member_reference", "after EntityGetter/getEntityCollisions(Entity, AABB, Predicate<Entity>)/call map", """
                    }; // Paper start - optimise entity hard collisions
                    predicate = predicate == null ? hardCollides : hardCollides.and(predicate);
                    return (entity != null && entity.hardCollides() ? this.getEntities(entity, aABB, predicate) : this.getHardCollidingEntities(entity, aABB, predicate))
                        .stream().map(Entity::getBoundingBox).map(Shapes::create);
                    // Paper end - optimise entity hard collisions
        """);
        *///?}
        source.replace("before EntityGetter/getNearestPlayer(double, double, double, double, Predicate<Entity>)", "after EntityGetter/getNearestPlayer(double, double, double, double, Predicate<Entity>)/x", """
            default Player findNearbyPlayer(Entity entity, double d0, @Nullable Predicate<Entity> predicate) { return this.getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), d0, predicate); } // Paper
            @Nullable default Player getNearestPlayer(double x, double y, double z, double maxDistance, @Nullable Predicate<Entity> targetPredicate) { // Paper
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

            // Paper end
            default boolean isAffectsSpawningPlayerNearby(double d0, double d1, double d2, double d3) {
                java.util.Iterator iterator = this.players().iterator();
                double d4;
                do {
                    Player entityhuman;
                    do {
                        if (!iterator.hasNext()) {
                            return false;
                        }

                        entityhuman = (Player) iterator.next();
                    } while (!EntitySelector.affectsSpawning.test(entityhuman));

                    d4 = entityhuman.distanceToSqr(d0, d1, d2);
                } while (d3 >= 0.0D && d4 >= d3 * d3);

                return true;
            }
            // Paper end
        """);
    }
}
