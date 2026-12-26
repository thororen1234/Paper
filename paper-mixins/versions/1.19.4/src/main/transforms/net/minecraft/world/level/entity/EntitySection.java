package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntitySection/getEntities(EntityTypeTest<T, U>, AABB, AbortableIterationConsumer<? super U>)/call tryCast", "after EntitySection/getEntities(EntityTypeTest<T, U>, AABB, AbortableIterationConsumer<? super U>)/call accept", """
                        if (entityAccess2 != null && entityAccess.getBoundingBox().intersects(box) && consumer.accept(entityAccess2).shouldAbort()) { // Paper - decompile fix
        """);
    }
}
