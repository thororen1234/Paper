package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IEntityAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use com", """
        import com.google.common.collect.ImmutableList;
        """);
        source.insert("after use com", """
        import org.bukkit.entity.HumanEntity;

        """);
        source.replace("before IEntityAccess/a(double, double, double, double, Predicate<Entity>)", "after IEntityAccess/a(double, double, double, double, Predicate<Entity>)/d0", """
            default EntityHuman findNearbyPlayer(Entity entity, double d0, @Nullable Predicate<Entity> predicate) { return this.findNearbyPlayer(entity.locX(), entity.locY(), entity.locZ(), d0, predicate); } // Paper
            @Nullable default EntityHuman findNearbyPlayer(double d0, double d1, double d2, double d3, @Nullable Predicate<Entity> predicate) { return a(d0, d1, d2, d3, predicate); } // Paper - OBFHELPER
            @Nullable default EntityHuman a(double d0, double d1, double d2, double d3, @Nullable Predicate<Entity> predicate) { // Paper
        """);
        source.insert("before IEntityAccess/findNearbyPlayer(Entity, double)", """
            // Paper start
            default List<HumanEntity> findNearbyBukkitPlayers(double x, double y, double z, double radius, boolean notSpectator) {
                return findNearbyBukkitPlayers(x, y, z, radius, notSpectator ? IEntitySelector.notSpectator() : IEntitySelector.canAITarget());
            }

            default List<HumanEntity> findNearbyBukkitPlayers(double x, double y, double z, double radius, @Nullable Predicate<Entity> predicate) {
                ImmutableList.Builder<HumanEntity> builder = ImmutableList.builder();

                for (EntityHuman human : this.getPlayers()) {
                    if (predicate == null || predicate.test(human)) {
                        double distanceSquared = human.getDistanceSquared(x, y, z);

                        if (radius < 0.0D || distanceSquared < radius * radius) {
                            builder.add(human.getBukkitEntity());
                        }
                    }
                }

                return builder.build();
            }
            // Paper end

        """);
        source.insert("after IEntityAccess/a(double, double, double, double, boolean)", """

            // Paper end
            default boolean isAffectsSpawningPlayerNearby(double d0, double d1, double d2, double d3) {
                Iterator iterator = this.getPlayers().iterator();
                double d4;
                do {
                    EntityHuman entityhuman;
                    do {
                        if (!iterator.hasNext()) {
                            return false;
                        }

                        entityhuman = (EntityHuman) iterator.next();
                    } while (!IEntitySelector.affectsSpawning.test(entityhuman));

                    d4 = entityhuman.getDistanceSquared(d0, d1, d2);
                } while (d3 >= 0.0D && d4 >= d3 * d3);

                return true;
            }
            // Paper end
        """);
        source.replace("after IEntityAccess/a(Class<? extends T>, PathfinderTargetCondition, EntityLiving, double, double, double, AxisAlignedBB)/d0", "tail IEntityAccess/a(Class<? extends T>, PathfinderTargetCondition, EntityLiving, double, double, double, AxisAlignedBB)", """
                return this.a(this.a(oclass, axisalignedbb, null), pathfindertargetcondition, entityliving, d0, d1, d2); // Paper - decompile fix
        """);
        source.replace("after IEntityAccess/b(Class<? extends T>, PathfinderTargetCondition, EntityLiving, double, double, double, AxisAlignedBB)/d0", "tail IEntityAccess/b(Class<? extends T>, PathfinderTargetCondition, EntityLiving, double, double, double, AxisAlignedBB)", """
                return this.a(this.b(oclass, axisalignedbb, null), pathfindertargetcondition, entityliving, d0, d1, d2); // Paper - decompile fix
        """);
        source.replace("after IEntityAccess/a(List<? extends T>, PathfinderTargetCondition, EntityLiving, double, double, double)/t0", "after IEntityAccess/a(List<? extends T>, PathfinderTargetCondition, EntityLiving, double, double, double)/iterator", """
                Iterator<? extends T> iterator = list.iterator(); // Paper - decompile fix
        """);
        source.replace("IEntityAccess/a(List<? extends T>, PathfinderTargetCondition, EntityLiving, double, double, double)/t1", """
                    T t1 = iterator.next(); // Paper - decompile fix
        """);
        source.replace("after IEntityAccess/a(Class<? extends T>, PathfinderTargetCondition, EntityLiving, AxisAlignedBB)/list1", "after IEntityAccess/a(Class<? extends T>, PathfinderTargetCondition, EntityLiving, AxisAlignedBB)/iterator", """
                Iterator<T> iterator = list.iterator(); // Paper - decompile fix
        """);
        source.replace("IEntityAccess/a(Class<? extends T>, PathfinderTargetCondition, EntityLiving, AxisAlignedBB)/t0", """
                    T t0 = iterator.next(); // Paper - decompile fix
        """);
        source.insert("before IEntityAccess/b(UUID)/i", """
                // Paper start - allow WorldServer to override
                return this.getPlayerByUUID(uuid);
            }
            @Nullable
            default EntityHuman getPlayerByUUID(UUID uuid) {
                // Paper end
        """);
    }
}
