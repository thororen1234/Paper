package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryMaterials implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RegistryMaterials/b", "after RegistryMaterials/d", """
            protected final RegistryID<T> b = new RegistryID<>(2048); // Paper - use bigger expected size to reduce collisions
            protected final BiMap<MinecraftKey, T> c = HashBiMap.create(2048); // Paper - use bigger expected size to reduce collisions
            protected T[] d; // Paper - Decompile fix
        """);
        source.replace("RegistryMaterials/a(Random)/new_array", """
                    this.d = (T[]) collection.toArray(new Object[collection.size()]); // Paper - Decompile fix
        """);
    }
}
