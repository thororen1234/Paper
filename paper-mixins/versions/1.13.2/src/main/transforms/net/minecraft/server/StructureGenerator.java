package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StructureGenerator/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettings>, BlockPosition, int, boolean)/structurestart", """
                                        if (!world.getWorldBorder().isChunkInBounds(chunkcoordintpair.x, chunkcoordintpair.z)) { continue; } // Paper
        """);
        source.replace("StructureGenerator/a(GeneratorAccess, ChunkGenerator<? extends GeneratorSettings>, SeededRandom, long)/ichunkaccess", """
                        IChunkAccess ichunkaccess = generatoraccess.getChunkProvider().getChunkAt(chunkcoordintpair.x, chunkcoordintpair.z, false, false); // CraftBukkit - don't load chunks
        """);
    }
}
