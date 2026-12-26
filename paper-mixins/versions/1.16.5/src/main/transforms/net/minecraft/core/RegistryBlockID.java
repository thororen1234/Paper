package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryBlockID implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RegistryBlockID/a(T, int)/call size", "after RegistryBlockID/a(T, int)/call add", """
                    this.c.add(null); // Paper - decompile fix
        """);
        source.insert("after RegistryBlockID/b(T)", """

            // Paper start - decompile fix
            @Override
            public int a(T t) {
                return getId(t);
            }
            // Paper end
        """);
        source.insert("before RegistryBlockID/a()", """
            public int size() { return this.a(); } // Paper - OBFHELPER
        """);
    }
}
