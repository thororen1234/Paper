package io.papermc.paper.transforms.net.minecraft.core.registries;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BuiltinRegistryBuilder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BuiltinRegistryBuilder/loaders", """
            // Paper start - registry api / freezing
            record Loader(Runnable runnable, ResourceKey<? extends Registry<?>> registry) implements Runnable {
                @Override
                public void run() {
                    runnable.run();
                    io.papermc.paper.registry.PaperRegistryAccess.instance().lockReferenceHolders(ResourceKey.createRegistryKey(registry.identifier()));
                }
            }
            // Paper end - registry api / freezing
            private final List<Loader> loaders = new ArrayList<>(); // Paper - registry api / freezing
        """);
        source.replace("BuiltinRegistryBuilder/internalRegister(ResourceKey<? extends Registry<T>>, R, BuiltinRegistryBuilder.RegistryBootstrap<T>)/call add", """
                io.papermc.paper.registry.PaperRegistryAccess.instance().registerRegistry(registry); // Paper - initialize API registry
                this.loaders.add(new Loader(() -> loader.run(registry), name)); // Paper start - registry api / freezing
        """);
        source.insert("before BuiltinRegistryBuilder/bootStrap()/call createContents", """
                // Paper start
                bootStrap(() -> {});
            }
            public void bootStrap(Runnable runnable) {
                // Paper end
                this.registry.freeze(); // Paper - freeze main registry early
        """);
        source.insert("before BuiltinRegistryBuilder/bootStrap()/call freeze", "        runnable.run(); // Paper\n");
        source.insert("before BuiltinRegistryBuilder/createContents()/call forEach", """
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
        source.insert("after BuiltinRegistryBuilder/freeze()/call bindBootstrappedTagsToEmpty", """
                    io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.runFreezeListeners(registry.key(), BuiltInRegistries.STATIC_ACCESS_CONVERSIONS); // Paper
        """);
    }
}
