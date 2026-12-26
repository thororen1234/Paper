package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SharedConstants implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SharedConstants/a()", """
            public static GameVersion getGameVersion() { return a(); } // Paper - OBFHELPER
        """);
    }
}
