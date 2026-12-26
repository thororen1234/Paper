package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ControllerMove implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ControllerMove/a", """
            protected final EntityInsentient a; public EntityInsentient getEntity() { return a; } // Paper - OBFHELPER
        """);
    }
}
