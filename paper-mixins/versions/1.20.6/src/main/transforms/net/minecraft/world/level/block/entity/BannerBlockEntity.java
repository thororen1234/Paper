package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BannerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BannerBlockEntity/annotation", "after BannerBlockEntity/name", """
            public Component name; // Paper - public
        """);
    }
}
