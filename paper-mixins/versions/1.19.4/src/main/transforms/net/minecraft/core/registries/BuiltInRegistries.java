package io.papermc.paper.transforms.net.minecraft.core.registries;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BuiltInRegistries implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BuiltInRegistries/internalRegister(ResourceKey<? extends Registry<T>>, R, BuiltInRegistries.RegistryBootstrap<T>, Lifecycle)/call put", "after BuiltInRegistries/internalRegister(ResourceKey<? extends Registry<T>>, R, BuiltInRegistries.RegistryBootstrap<T>, Lifecycle)/call register", """
                WRITABLE_REGISTRY.register((ResourceKey) key, registry, lifecycle); // Paper - decompile fix
        """);
        source.insert("head BuiltInRegistries/bootStrap()", """
                // Paper start
                bootStrap(() -> {});
            }
            public static void bootStrap(Runnable runnable) {
                // Paper end
        """);
        source.insert("before BuiltInRegistries/bootStrap()/call freeze", """
                runnable.run(); // Paper
        """);
    }
}
