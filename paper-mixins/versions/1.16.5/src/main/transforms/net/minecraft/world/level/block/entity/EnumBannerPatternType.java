package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnumBannerPatternType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnumBannerPatternType/b()", """
            public String getIdentifier() { return this.b(); } // Paper - OBFHELPER
        """);
    }
}
