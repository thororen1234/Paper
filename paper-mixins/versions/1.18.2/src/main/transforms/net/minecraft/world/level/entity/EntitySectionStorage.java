package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySectionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EntitySectionStorage/getEntities(AABB, Consumer<T>)", """
                // Paper start
                this.getEntities(box, action, false);
            }
            public void getEntities(AABB box, Consumer<T> action, boolean isContainerSearch) {
                // Paper end
        """);
        source.insert("after EntitySectionStorage/getEntities(AABB, Consumer<T>)/section", """
                    if (isContainerSearch && section.inventoryEntityCount <= 0) return; // Paper
        """);
        source.insert("after EntitySectionStorage/getEntities(EntityTypeTest<T, U>, AABB, Consumer<U>)/section", """
                    if (filter.getBaseClass() == net.minecraft.world.entity.item.ItemEntity.class && section.itemCount <= 0) return; // Paper
        """);
    }
}
