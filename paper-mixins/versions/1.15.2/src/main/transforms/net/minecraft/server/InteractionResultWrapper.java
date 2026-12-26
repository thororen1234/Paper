package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InteractionResultWrapper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before InteractionResultWrapper/a()", """
            public EnumInteractionResult getResult() { return this.a(); } // Paper - OBFHELPER
        """);
    }
}
