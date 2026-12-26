package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Enchantments implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Enchantments/C", """
            public static final Enchantment C = a("mending"); public static final Enchantment MENDING = C; // Paper - OBFHELPER
        """);
    }
}
