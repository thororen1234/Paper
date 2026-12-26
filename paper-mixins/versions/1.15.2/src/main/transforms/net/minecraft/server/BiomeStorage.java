package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BiomeStorage/a()/i", "after BiomeStorage/a()/call a", """
                    aint[i] = IRegistry.BIOME.a(this.g[i]); // CraftBukkit - decompile error
        """);
        source.replace("BiomeStorage/a(PacketDataSerializer)/call a", """
                    packetdataserializer.writeInt(IRegistry.BIOME.a(biomebase)); // CraftBukkit - decompile error
        """);
        source.insert("tail BiomeStorage", """

            // CraftBukkit start
            public void setBiome(int i, int j, int k, BiomeBase biome) {
                int l = i & BiomeStorage.b;
                int i1 = MathHelper.clamp(j, 0, BiomeStorage.c);
                int j1 = k & BiomeStorage.b;

                this.g[i1 << BiomeStorage.e + BiomeStorage.e | j1 << BiomeStorage.e | l] = biome;
            }
            // CraftBukkit end
        """);
    }
}
