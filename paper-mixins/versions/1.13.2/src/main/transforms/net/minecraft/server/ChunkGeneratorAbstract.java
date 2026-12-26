package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGeneratorAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkGeneratorAbstract/getStructureStartCache(StructureGenerator<? extends WorldGenFeatureConfiguration>)/int_literal", """
                    return new ExpiringMap<>(8192, 10000); // Paper - already synchronized
        """);
        source.replace("ChunkGeneratorAbstract/getStructureCache(StructureGenerator<? extends WorldGenFeatureConfiguration>)/int_literal", """
                    return new ExpiringMap<>(8192, 10000); // Paper - already synchronized
        """);
        source.insert("tail ChunkGeneratorAbstract", """

            // Spigot start
            @Override
            public World getWorld() {
                return this.a.getMinecraftWorld();
            }
            // Spigot end
        """);
    }
}
