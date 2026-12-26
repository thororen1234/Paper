package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnumCreatureType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnumCreatureType/a()", """
            public boolean matches(Entity entity) { return innerClass().isAssignableFrom(entity.getClass()); } // Paper
            public Class<? extends IAnimal> innerClass() { return this.a(); } // Paper - OBFHELPER
        """);
    }
}
