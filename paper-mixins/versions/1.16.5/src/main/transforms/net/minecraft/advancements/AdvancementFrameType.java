package io.papermc.paper.transforms.net.minecraft.advancements;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AdvancementFrameType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AdvancementFrameType/a()", """
            public final String getId() { return this.a(); } // Paper - OBFHELPER
        """);
    }
}
