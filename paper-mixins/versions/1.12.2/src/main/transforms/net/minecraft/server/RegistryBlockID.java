package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryBlockID implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RegistryBlockID/a(T, int)/call size", "after RegistryBlockID/a(T, int)/call add", """
                    this.b.add(null); // Paper - Fix decompile error
        """);
        source.insert("before RegistryBlockID/a()", """
            public int size() { return this.a(); } // Paper - Anti-Xray - OBFHELPER
        """);
    }
}
