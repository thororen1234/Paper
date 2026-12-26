package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySectionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntitySectionStorage/getAllChunksWithExistingSections()/longSet", "before EntitySectionStorage/getAllChunksWithExistingSections()/call add", """
                this.sections.keySet().forEach((java.util.function.LongConsumer) (sectionPos) -> { // Paper - decompile fix
        """);
        source.insert("head EntitySectionStorage/getEntities(AABB, Consumer<T>)", """
                // Paper start
                this.getEntities(box, action, false);
            }
            public void getEntities(AABB box, Consumer<T> action, boolean isContainerSearch) {
                // Paper end
        """);
        source.insert("after EntitySectionStorage/getEntities(AABB, Consumer<T>)/entitySection", """
                    if (isContainerSearch && entitySection.inventoryEntityCount <= 0) return; // Paper
        """);
        source.insert("after EntitySectionStorage/getEntities(EntityTypeTest<T, U>, AABB, Consumer<U>)/entitySection", """
                    if (filter.getBaseClass() == net.minecraft.world.entity.item.ItemEntity.class && entitySection.itemCount <= 0) return; // Paper
        """);
    }
}
