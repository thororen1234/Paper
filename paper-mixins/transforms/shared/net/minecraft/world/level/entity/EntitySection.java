package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntitySection/add(T)", """
            // Paper start - support retrieving all entities, regardless of whether they are accessible
            public void getEntities(java.util.List<T> into) {
                into.addAll(this.storage);
            }
            // Paper end - support retrieving all entities, regardless of whether they are accessible

        """);
    }
}
