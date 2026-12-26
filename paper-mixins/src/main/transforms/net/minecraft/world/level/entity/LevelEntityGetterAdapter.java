package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelEntityGetterAdapter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LevelEntityGetterAdapter/sectionStorage", "    public final EntitySectionStorage<T> sectionStorage; // Paper - public\n");
    }
}
