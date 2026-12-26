package io.papermc.paper.transforms.net.minecraft.advancements;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AdvancementDisplay implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AdvancementDisplay/e()", """
            public final AdvancementFrameType getFrameType() { return this.e(); } // Paper - OBFHELPER
        """);
        source.insert("before AdvancementDisplay/i()", """
            public final boolean shouldAnnounceToChat() { return this.i(); } // Paper - OBFHELPER
        """);
    }
}
