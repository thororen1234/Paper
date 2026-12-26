package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IEntityAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before IEntityAccess/b(Entity, AxisAlignedBB, Set<Entity>)", """
            // Paper start - optimise hard collision
            /**
             * Not guaranteed to only return hard colliding entites
             */
            default List<Entity> getHardCollidingEntities(@Nullable Entity entity, AxisAlignedBB axisalignedbb) {
                return this.getEntities(entity, axisalignedbb);
            }
            // Paper end - optimise hard collision

        """);
        source.replace("head IEntityAccess/b(Entity, AxisAlignedBB, Set<Entity>)", "after IEntityAccess/b(Entity, AxisAlignedBB, Set<Entity>)/call a", """
                // Paper start - remove streams from entity collision
                if (axisalignedbb.getAverageSideLength() < 1.0E-7D) {
        """);
        source.replace("after IEntityAccess/b(Entity, AxisAlignedBB, Set<Entity>)/call empty", "after IEntityAccess/b(Entity, AxisAlignedBB, Set<Entity>)/stream", """
                }
                return getEntityCollisions(entity, axisalignedbb, set, false).stream();
            }
            default List<VoxelShape> getEntityCollisions(@Nullable Entity entity, AxisAlignedBB axisalignedbb, Set<Entity> set, boolean returnFast) {
                AxisAlignedBB selection = axisalignedbb.grow(1.0E-7D);
                List<Entity> entities = entity != null && entity.hardCollides() ? getEntities(entity, selection) : getHardCollidingEntities(entity, selection);
                List<VoxelShape> shapes = new java.util.ArrayList<>();
        """);
        source.replace("before IEntityAccess/b(Entity, AxisAlignedBB, Set<Entity>)/call getClass", "after IEntityAccess/b(Entity, AxisAlignedBB, Set<Entity>)/call map", """
                for (Entity otherEntity : entities) {
                    if (!set.isEmpty() && set.contains(otherEntity)) {
                        continue;
                    }

                    if (entity != null && entity.isSameVehicle(otherEntity)) {
                        continue;
                    }

                    AxisAlignedBB otherEntityBox = otherEntity.getCollisionBox();

                    if (otherEntityBox != null && selection.intersects(otherEntityBox)) {
                        shapes.add(VoxelShapes.of(otherEntityBox));
                        if (returnFast) return shapes;
                    }

                    if (entity != null) {
                        AxisAlignedBB otherEntityHardBox = entity.getHardCollisionBox(otherEntity);

                        if (otherEntityHardBox != null && selection.intersects(otherEntityHardBox)) {
                            shapes.add(VoxelShapes.of(otherEntityHardBox));
                            if (returnFast) return shapes;
                        }
                    }
        """);
        source.insert("tail IEntityAccess/b(Entity, AxisAlignedBB, Set<Entity>)", """

                return shapes;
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
