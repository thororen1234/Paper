package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryLoadTask implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RegistryLoadTask/registry", "    final WritableRegistry<T> registry; // Paper - package-private\n");
        source.insert("after RegistryLoadTask/<init>(RegistryDataLoader.RegistryData<T>, Lifecycle, Map<ResourceKey<?>, Exception>)/call createRegistrationLookup", """
                io.papermc.paper.registry.PaperRegistryAccess.instance().registerRegistry(this.registry); // Paper - initialize API registry
        """);
        source.replace("RegistryLoadTask/registerElements(Stream<RegistryLoadTask.PendingRegistration<T>>)/elements", """
            protected void registerElements(final Stream<RegistryLoadTask.PendingRegistration<T>> elements, final io.papermc.paper.registry.data.util.Conversions conversions) { // Paper - pass conversions
        """);
        source.replace("RegistryLoadTask/registerElements(Stream<RegistryLoadTask.PendingRegistration<T>>)/call register", """
                            .ifLeft(value -> io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.registerWithListeners(this.registry, element.key, (T)value, element.registrationInfo, conversions)) // Paper - register with listeners
        """);
    }
}
