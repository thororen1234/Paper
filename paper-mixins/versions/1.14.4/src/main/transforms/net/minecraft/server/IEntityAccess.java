package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IEntityAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after IEntityAccess/a(Entity, AxisAlignedBB, Set<Entity>)/call g", "after IEntityAccess/a(Entity, AxisAlignedBB, Set<Entity>)/call stream", """
                    Stream<AxisAlignedBB> stream = this.getEntities(entity, axisalignedbb1).stream().filter((entity1) -> { // Paper - decompile fix
        """);
        source.replace("before IEntityAccess/a(Entity, AxisAlignedBB, Set<Entity>)/call getClass", "before IEntityAccess/a(Entity, AxisAlignedBB, Set<Entity>)/call map", "");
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
    }
}
