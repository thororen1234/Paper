package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryMaterials implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RegistryMaterials/b(V)", """
            @Nullable public K getByValue(V value) { return this.b(value); } // Paper - OBFHELPER
        """);
    }
}
