package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldProviderHell implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.15.2 {
        source.replace("after WorldProviderHell/getChunkGenerator()/call b", "tail WorldProviderHell/getChunkGenerator()", """
                return ChunkGeneratorType.b.create(this.b, BiomeLayout.b.a(((BiomeLayoutFixedConfiguration) BiomeLayout.b.a(this.b.getWorldData())).a(Biomes.NETHER)), generatorsettingsnether); // CraftBukkit - decompile error
        """);
        //?}
        source.replace("head WorldProviderHell/getWorldBorder()/anonymous/getCenterX()/block", "tail WorldProviderHell/getWorldBorder()/anonymous/getCenterX()", """
                        return super.getCenterX(); // CraftBukkit
        """);
        source.replace("head WorldProviderHell/getWorldBorder()/anonymous/getCenterZ()/block", "tail WorldProviderHell/getWorldBorder()/anonymous/getCenterZ()", """
                        return super.getCenterZ(); // CraftBukkit
        """);
        source.insert("before WorldProviderHell/getDimensionManager()", """
            // CraftBukkit start
            /*
        """);
        source.insert("tail WorldProviderHell", """
            */
            // CraftBukkit end
        """);
    }
}
