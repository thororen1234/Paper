package io.papermc.paper.transforms.net.minecraft.core.registries;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BuiltInRegistries implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BuiltInRegistries/REGISTRY", """
            // Paper start - add built-in registry conversions
            public static final io.papermc.paper.registry.data.util.Conversions BUILT_IN_CONVERSIONS = new io.papermc.paper.registry.data.util.Conversions(new net.minecraft.resources.RegistryOps.RegistryInfoLookup() {
                @Override
                public <T> java.util.Optional<net.minecraft.resources.RegistryOps.RegistryInfo<T>> lookup(final ResourceKey<? extends Registry<? extends T>> registryRef) {
                    final Registry<T> registry = net.minecraft.server.RegistryLayer.STATIC_ACCESS.registryOrThrow(registryRef);
                    return java.util.Optional.of(
                        new net.minecraft.resources.RegistryOps.RegistryInfo<>(registry.asLookup(), registry.asTagAddingLookup(), Lifecycle.experimental())
                    );
                }
            });
            // Paper end - add built-in registry conversions
        """);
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
                REGISTRY.freeze(); // Paper - freeze main registry early
        """);
        source.insert("before BuiltInRegistries/bootStrap()/call freeze", """
                runnable.run(); // Paper
        """);
        source.insert("after BuiltInRegistries/freeze()/registry", """
                    io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.runFreezeListeners(registry.key(), BUILT_IN_CONVERSIONS); // Paper
        """);
    }
}
