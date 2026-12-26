package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResourceKey implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ResourceKey/a(ResourceKey<? extends IRegistry<T>>, MinecraftKey)", """
            public static <T> ResourceKey<T> newResourceKey(ResourceKey<? extends IRegistry<T>> registryKey, MinecraftKey minecraftKey) { return a(registryKey, minecraftKey); } // Paper - OBFHELPER
        """);
        source.insert("before ResourceKey/a()", """
            public MinecraftKey getLocation() { return a(); } // Paper - OBFHELPER
        """);
    }
}
