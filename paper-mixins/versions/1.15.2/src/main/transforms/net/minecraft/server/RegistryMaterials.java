package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryMaterials implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RegistryMaterials/b", "after RegistryMaterials/c", """
            protected final RegistryID<T> b = new RegistryID<>(2048); // Paper - use bigger expected size to reduce collisions
            protected final BiMap<MinecraftKey, T> c = HashBiMap.create(2048); // Paper - use bigger expected size to reduce collisions
        """);
        source.insert("head RegistryMaterials/<init>()", """
            public T deleteValue(MinecraftKey minecraftkey, T value) {
                this.b.removeValue(value); // Diff 1
                this.d = null; // Diff 2
                return this.c.remove(minecraftkey); // Diff 3
            }
        """);
        source.replace("after RegistryMaterials/a(int, MinecraftKey, V)/i", "after RegistryMaterials/a(int, MinecraftKey, V)/call a", """
                this.b.a(v0, i); // Paper - diff above 1
        """);
        source.replace("RegistryMaterials/a(int, MinecraftKey, V)/null_literal", """
                this.d = null; // Diff 2
        """);
        source.replace("RegistryMaterials/a(int, MinecraftKey, V)/call put", """
                this.c.put(minecraftkey, v0); // Paper - diff3
        """);
        source.replace("before RegistryMaterials/a(Random)/array_access", "tail RegistryMaterials/a(Random)", """
                return (T) this.d[random.nextInt(this.d.length)]; // Paper - Decompile fix
        """);
    }
}
