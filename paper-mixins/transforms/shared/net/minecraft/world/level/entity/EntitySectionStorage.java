package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySectionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntitySectionStorage/forEachAccessibleNonEmptySection(AABB, AbortableIterationConsumer<EntitySection<T>>)", """
            // Paper start - support retrieving all entities, regardless of whether they are accessible
            public Iterable<T> getAllEntities() {
                java.util.List<T> ret = new java.util.ArrayList<>();
                for (EntitySection<T> section : this.sections.values()) {
                    section.getEntities(ret);
                }
                return ret;
            }
            // Paper end - support retrieving all entities, regardless of whether they are accessible

        """);
    }
}
