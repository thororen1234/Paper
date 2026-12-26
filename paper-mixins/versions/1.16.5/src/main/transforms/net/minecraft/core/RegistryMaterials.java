package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryMaterials implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access lang3", """
        import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap; // Paper
        """);
        source.replace("after RegistryMaterials/bf", "after RegistryMaterials/bg", """
            private final Reference2IntOpenHashMap<T> bg = new Reference2IntOpenHashMap<T>(2048);// Paper - use bigger expected size to reduce collisions and direct intent for FastUtil to be identity map
        """);
        source.replace("after RegistryMaterials/<init>(ResourceKey<? extends IRegistry<T>>, Lifecycle)/int_literal", "after RegistryMaterials/<init>(ResourceKey<? extends IRegistry<T>>, Lifecycle)/call newIdentityHashMap", """
                this.bh = HashBiMap.create(2048); // Paper - use bigger expected size to reduce collisions
                this.bi = HashBiMap.create(2048); // Paper - use bigger expected size to reduce collisions
                this.bj = new java.util.IdentityHashMap<>(2048); // Paper - use bigger expected size to reduce collisions
        """);
        source.replace("before RegistryMaterials/a(Random)/call a", "tail RegistryMaterials/a(Random)", """
                return (T) SystemUtils.a(this.b, random);  // Paper - Decompile fix
        """);
        source.replace("RegistryMaterials/a(ResourceKey<? extends IRegistry<T>>, Lifecycle, Codec<T>)/t0", """
                        T t0 = (T) iterator.next(); // Paper - Decompile fix
        """);
    }
}
