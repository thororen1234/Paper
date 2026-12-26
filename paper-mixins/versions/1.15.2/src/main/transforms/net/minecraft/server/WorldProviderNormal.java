package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldProviderNormal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldProviderNormal/getDimensionManager()", """
            // CraftBukkit start
            /*
        """);
        source.insert("after WorldProviderNormal/getDimensionManager()", """
            */
            // CraftBukkit end
        """);
        source.replace("WorldProviderNormal/getChunkGenerator()/use chunkgeneratortype", """
                    return chunkgeneratortype.create(this.b, biomelayout.a(biomelayoutfixedconfiguration), generatorsettingsflat); // CraftBukkit - decompile error
        """);
        source.replace("before WorldProviderNormal/getChunkGenerator()/use chunkgeneratortype1", "before WorldProviderNormal/getChunkGenerator()/access g", """
                    return chunkgeneratortype1.create(this.b, biomelayout.a(biomelayoutfixedconfiguration1), chunkgeneratortype1.a()); // CraftBukkit - decompile error
        """);
        source.replace("WorldProviderNormal/getChunkGenerator()/use biomelayoutoverworldconfiguration", """
                    return chunkgeneratortype4.create(this.b, biomelayout1.a(biomelayoutoverworldconfiguration), generatorsettingsoverworld); // CraftBukkit - decompile error
        """);
        source.replace("WorldProviderNormal/getChunkGenerator()/use biomelayoutfixedconfiguration2", """
                            worldchunkmanager = biomelayout.a(biomelayoutfixedconfiguration2); // CraftBukkit - decompile error
        """);
        source.replace("WorldProviderNormal/getChunkGenerator()/use biomelayoutcheckerboardconfiguration", """
                            worldchunkmanager = biomelayout2.a(biomelayoutcheckerboardconfiguration); // CraftBukkit - decompile error
        """);
        source.replace("WorldProviderNormal/getChunkGenerator()/use biomelayoutoverworldconfiguration1", """
                            worldchunkmanager = biomelayout1.a(biomelayoutoverworldconfiguration1); // CraftBukkit - decompile error
        """);
        source.replace("head WorldProviderNormal/getChunkGenerator()/block [12/18]", "tail WorldProviderNormal/getChunkGenerator()/block [12/18]", """
                        worldchunkmanager = biomelayout.a(((BiomeLayoutFixedConfiguration) biomelayout.a(this.b.getWorldData())).a(Biomes.OCEAN)); // CraftBukkit - decompile error
        """);
    }
}
