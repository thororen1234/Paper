package io.papermc.paper.transforms.net.minecraft.core.registries;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BuiltInRegistries implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after BuiltInRegistries/REGISTRY", """
                // Paper start - add built-in registry conversions
                public static final io.papermc.paper.registry.data.util.Conversions STATIC_ACCESS_CONVERSIONS = new io.papermc.paper.registry.data.util.Conversions(
                    new net.minecraft.resources.RegistryOps.HolderLookupAdapter(net.minecraft.server.RegistryLayer.STATIC_ACCESS)
                );
                // Paper end - add built-in registry conversions
            """);
            source.insert("before BuiltInRegistries/internalRegister(ResourceKey<? extends Registry<T>>, R, BuiltInRegistries.RegistryBootstrap<T>)/key", """
                    io.papermc.paper.registry.PaperRegistryAccess.instance().registerRegistry(registry); // Paper - initialize API registry
            """);
            source.insert("before BuiltInRegistries/bootStrap()/call createContents", """
                    // Paper start
                    bootStrap(() -> {});
                }
                public static void bootStrap(Runnable runnable) {
                    // Paper end
                    REGISTRY.freeze(); // Paper - freeze main registry early
            """);
            source.insert("before BuiltInRegistries/bootStrap()/call freeze", "        runnable.run(); // Paper\n");
            source.insert("before BuiltInRegistries/createContents()/call forEach", """
                    // Paper start - class-load org.bukkit.Registry
                    // we have to class-load Registry here to create all the CraftRegistry instances
                    // that will be created when Registry is class-loaded before RegistryAccess#getRegistry
                    // would try to create them in lockReferenceHolder
                    try {
                        Class.forName(org.bukkit.Registry.class.getName());
                    } catch (final ClassNotFoundException ex) {
                        throw new RuntimeException(ex);
                    }
                    // Paper end - class-load org.bukkit.Registry
            """);
            source.insert("after BuiltInRegistries/createContents()/if", """
                        io.papermc.paper.registry.PaperRegistryAccess.instance().lockReferenceHolders(ResourceKey.createRegistryKey(key)); // Paper - lock reference holder creation
            """);
            source.insert("after BuiltInRegistries/freeze()/call bindBootstrappedTagsToEmpty", """
                        io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.runFreezeListeners(registry.key(), STATIC_ACCESS_CONVERSIONS); // Paper
            """);
        } else {
            source.insert("after BuiltInRegistries/call build", """
                public static final io.papermc.paper.registry.data.util.Conversions STATIC_ACCESS_CONVERSIONS = new io.papermc.paper.registry.data.util.Conversions(net.minecraft.server.RegistryLayer.STATIC_ACCESS); // Paper - registry api / freezing
            """);
            source.replace("BuiltInRegistries/bootStrap()/call bootStrap", """
                    // Paper start
                    bootStrap(() -> {});
                }
                public static void bootStrap(Runnable runnable) {
                    BUILDER.bootStrap(runnable);
                    // Paper end
            """);
        }
    }
}
