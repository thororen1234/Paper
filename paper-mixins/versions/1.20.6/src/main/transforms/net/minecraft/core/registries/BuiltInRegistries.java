package io.papermc.paper.transforms.net.minecraft.core.registries;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BuiltInRegistries implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BuiltInRegistries/internalRegister(ResourceKey<? extends Registry<T>>, R, BuiltInRegistries.RegistryBootstrap<T>)/plus", """
                io.papermc.paper.registry.PaperRegistryAccess.instance().registerRegistry(registry.key(), registry); // Paper - initialize API registry
        """);
        source.replace("after BuiltInRegistries/internalRegister(ResourceKey<? extends Registry<T>>, R, BuiltInRegistries.RegistryBootstrap<T>)/call put", "before BuiltInRegistries/internalRegister(ResourceKey<? extends Registry<T>>, R, BuiltInRegistries.RegistryBootstrap<T>)/return", """
                WRITABLE_REGISTRY.register((ResourceKey)key, registry, RegistrationInfo.BUILT_IN); // Paper - decompile fix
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
