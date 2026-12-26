package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryMaterials implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RegistryMaterials/a", "after RegistryMaterials/d", """
            protected final RegistryID<V> b = new RegistryID<V>(2048); // Paper - use bigger expected size to reduce collisions
            protected final BiMap<MinecraftKey, V> c = HashBiMap.create(2048); // Paper - use bigger expected size to reduce collisions
            protected V[] d; // Paper - Decompile fix
        """);
        source.replace("RegistryMaterials/a(Random)/new_array", """
                    this.d = (V[]) collection.toArray(new Object[collection.size()]); // Paper - Decompile fix
        """);
    }
}
