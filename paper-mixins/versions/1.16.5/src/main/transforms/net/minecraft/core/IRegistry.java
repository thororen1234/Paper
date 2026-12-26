package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after IRegistry/K", "after IRegistry/L", """
            public static final ResourceKey<IRegistry<World>> L = a("dimension"); public static final ResourceKey<IRegistry<World>> getWorldRegistry() { return L; } // Paper - OBFHELPER
        """);
        source.replace("after IRegistry/a(ResourceKey<? extends IRegistry<T>>, R, Supplier<T>, Lifecycle)/call put", "after IRegistry/a(ResourceKey<? extends IRegistry<T>>, R, Supplier<T>, Lifecycle)/iregistrywritable", """
                IRegistryWritable iregistrywritable = IRegistry.e; // Paper - decompile fix
        """);
        source.replace("before IRegistry/a(ResourceKey<? extends IRegistry<T>>, R, Supplier<T>, Lifecycle)/return", "tail IRegistry/a(ResourceKey<? extends IRegistry<T>>, R, Supplier<T>, Lifecycle)", """
                return (R) iregistrywritable.a(resourcekey, (Object) r0, lifecycle); // Paper - decompile fix
        """);
        source.insert("before IRegistry/a(ResourceKey<T>)", """
            @Nullable public final T get(@Nullable ResourceKey<T> resourcekey) { return this.a(resourcekey); } // Paper - OBFHELPER
        """);
        source.replace("head IRegistry/a(IRegistry<V>, MinecraftKey, T)", "tail IRegistry/a(IRegistry<V>, MinecraftKey, T)", """
                return ((IRegistryWritable<V>) iregistry).a(ResourceKey.a(iregistry.b, minecraftkey), t0, Lifecycle.stable()); // Paper - decompile fix
        """);
        source.replace("head IRegistry/a(IRegistry<V>, int, String, T)", "tail IRegistry/a(IRegistry<V>, int, String, T)", """
                return ((IRegistryWritable<V>) iregistry).a(i, ResourceKey.a(iregistry.b, new MinecraftKey(s)), t0, Lifecycle.stable()); // Paper - decompile fix
        """);
    }
}
