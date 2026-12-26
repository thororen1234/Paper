package io.papermc.paper.transforms.net.minecraft.world.entity.ai.attributes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AttributeRanged implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after AttributeRanged/a", "after AttributeRanged/maximum", """
            public double maximum; // Spigot
        """);
        source.insert("after AttributeRanged/a(double)/d0", """
                if (d0 != d0) return getDefault(); // CraftBukkit

        """);
    }
}
