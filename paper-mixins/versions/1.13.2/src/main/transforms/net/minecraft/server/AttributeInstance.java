package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AttributeInstance implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail AttributeInstance/b(AttributeModifier)", """
            default void addModifier(AttributeModifier modifier) { b(modifier); } // Paper - OBFHELPER
        """);
        source.insert("tail AttributeInstance/c(AttributeModifier)", """
            default void removeModifier(AttributeModifier modifier) { c(modifier); } // Paper - OBFHELPER
        """);
    }
}
