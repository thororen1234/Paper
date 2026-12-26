package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelEntityGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head LevelEntityGetter/get(AABB, Consumer<T>)", """
            void get(AABB box, Consumer<T> action, boolean isContainerSearch); // Paper
        """);
    }
}
