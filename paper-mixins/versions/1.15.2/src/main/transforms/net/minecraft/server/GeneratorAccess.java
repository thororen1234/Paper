package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GeneratorAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GeneratorAccess/b(Entity, AxisAlignedBB, Set<Entity>)", """
            @Override default java.util.List<VoxelShape> getEntityCollisions(@Nullable Entity entity, AxisAlignedBB axisalignedbb, Set<Entity> set, boolean returnFast) {return IEntityAccess.super.getEntityCollisions(entity, axisalignedbb, set, returnFast); } // Paper
        """);
    }
}
