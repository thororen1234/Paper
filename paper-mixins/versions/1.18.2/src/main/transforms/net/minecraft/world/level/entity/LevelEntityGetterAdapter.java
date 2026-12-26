package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelEntityGetterAdapter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LevelEntityGetterAdapter/get(AABB, Consumer<T>)/box", "tail LevelEntityGetterAdapter/get(AABB, Consumer<T>)", """
                // Paper start
                this.get(box, action, false);
            }
            @Override
            public void get(AABB box, Consumer<T> action, boolean isContainerSearch) {
                this.sectionStorage.getEntities(box, action, isContainerSearch);
                // Paper end
        """);
    }
}
