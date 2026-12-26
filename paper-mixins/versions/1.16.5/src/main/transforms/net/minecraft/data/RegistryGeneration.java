package io.papermc.paper.transforms.net.minecraft.data;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryGeneration implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RegistryGeneration/g", "after RegistryGeneration/h", """
            public static final IRegistry<WorldGenFeatureDefinedStructurePoolTemplate> h = a(IRegistry.ax, () -> WorldGenFeaturePieces.a()); // Paper - MC-197271
        """);
        source.replace("RegistryGeneration/j", """
            public static final IRegistry<GeneratorSettingBase> j = a(IRegistry.ar, () -> GeneratorSettingBase.i()); // Paper - MC-197271
        """);
        source.replace("after RegistryGeneration/a(ResourceKey<? extends IRegistry<T>>, R, Supplier<T>, Lifecycle)/call put", "after RegistryGeneration/a(ResourceKey<? extends IRegistry<T>>, R, Supplier<T>, Lifecycle)/iregistrywritable", """
                IRegistryWritable<R> iregistrywritable = (IRegistryWritable<R>) RegistryGeneration.l; // Paper - decompile fix
        """);
        source.replace("before RegistryGeneration/a(ResourceKey<? extends IRegistry<T>>, R, Supplier<T>, Lifecycle)/return", "tail RegistryGeneration/a(ResourceKey<? extends IRegistry<T>>, R, Supplier<T>, Lifecycle)", """
                return (R) iregistrywritable.a((ResourceKey<R>) resourcekey, r0, lifecycle); // Paper - decompile fix
        """);
        source.replace("head RegistryGeneration/a(IRegistry<V>, MinecraftKey, T)", "tail RegistryGeneration/a(IRegistry<V>, MinecraftKey, T)", """
                return (T) ((IRegistryWritable) iregistry).a(ResourceKey.a(iregistry.f(), minecraftkey), t0, Lifecycle.stable()); // Paper - decompile fix
        """);
        source.replace("head RegistryGeneration/a(IRegistry<V>, int, ResourceKey<V>, T)", "tail RegistryGeneration/a(IRegistry<V>, int, ResourceKey<V>, T)", """
                return (T) ((IRegistryWritable) iregistry).a(i, resourcekey, t0, Lifecycle.stable()); // Paper - decompile fix
        """);
    }
}
