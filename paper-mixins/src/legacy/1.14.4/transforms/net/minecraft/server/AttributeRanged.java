package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AttributeRanged implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.14.4 {
        source.replace("after AttributeRanged/a", "before AttributeRanged/c", """
            public double maximum; // Spigot
        """);
        source.insert("after AttributeRanged/a(double)/d0",
        //?} else if >= 1.13.2 {
        /*source.replace("after AttributeRanged/a", "before AttributeRanged/c", """
            public double maximum; // Spigot
        """);
        source.insert("head AttributeRanged/a(double)",
        *///?} else {
        /*source.replace("after AttributeRanged/a", "after AttributeRanged/b", """
            public double b; // Spigot
        """);
        source.insert("head AttributeRanged/a(double)",
        *///?}
            """
                if (d0 != d0) return getDefault(); // CraftBukkit

        """);
    }
}
