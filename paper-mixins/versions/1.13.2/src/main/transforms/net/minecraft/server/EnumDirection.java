package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnumDirection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnumDirection/c()", """
            public final EnumDirection.EnumAxisDirection getAxisDirection() { return c(); } // Paper - OBFHELPER
        """);
        source.insert("before EnumDirection/e()", """
            public final EnumDirection rotateY() { return e(); } // Paper - OBFHELPER
        """);
        source.insert("before EnumDirection/EnumAxisDirection/a()", """
                public final int getOffset() { return a(); } // Paper - OBFHELPER
        """);
    }
}
