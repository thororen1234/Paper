package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IEntityAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Set", """
        import java.util.Arrays; // Paper
        import java.util.ArrayList; // Paper
        import java.util.Collections; // Paper
        """);
        source.insert("head IEntityAccess/a(Entity, VoxelShape, Set<Entity>)", """
                return getEmptyCollisionShapes(entity, voxelshape, set).stream(); // Paper
            }

            // Paper start - Use lists instead of streams
            default List<VoxelShape> getEmptyCollisionShapes(@Nullable Entity entity, VoxelShape voxelshape, Set<Entity> set) {
        """);
        source.replace("IEntityAccess/a(Entity, VoxelShape, Set<Entity>)/call empty", """
                    return Collections.emptyList();
        """);
        source.replace("before IEntityAccess/a(Entity, VoxelShape, Set<Entity>)/call g", "after IEntityAccess/a(Entity, VoxelShape, Set<Entity>)/call flatMap", """
                    List<VoxelShape> shapes = new ArrayList<>();
                    for (Entity e : this.getEntities(entity, axisalignedbb.g(0.25D))) {
                        if (!(!set.contains(e) && (entity == null || !entity.x(e)))) continue;

                        List<AxisAlignedBB> alignedBBs = Arrays.asList(e.al(), entity == null ? null : entity.j(e));
                        for (AxisAlignedBB axisAlignedBB : alignedBBs) {
                            if (axisAlignedBB != null && axisAlignedBB.c(axisalignedbb)) {
                                shapes.add(VoxelShapes.a(axisalignedbb));
                            }
                        }
                    }

                    return shapes;
        """);
        source.insert("tail IEntityAccess", """
            // Paper end
        """);
    }
}
