package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenGroundBush implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail WorldGenGroundBush/a(VirtualLevelWritable, Random, BlockPosition, Set<BlockPosition>, Set<BlockPosition>, StructureBoundingBox, WorldGenFeatureTreeConfiguration)/block [2/6]", """
                // CraftBukkit start - Return false if gen was unsuccessful
                } else {
                    return false;
        """);
        source.insert("after WorldGenGroundBush/a(VirtualLevelWritable, Random, BlockPosition, Set<BlockPosition>, Set<BlockPosition>, StructureBoundingBox, WorldGenFeatureTreeConfiguration)/if [1/2]", """
                // CraftBukkit end
        """);
        source.insert("tail WorldGenGroundBush", """

            // CraftBukkit start - decompile error
            @Override
            public boolean generate(GeneratorAccess generatoraccess, ChunkGenerator<? extends GeneratorSettingsDefault> chunkgenerator, Random random, BlockPosition blockposition, WorldGenFeatureTreeConfiguration fc) {
                return super.a(generatoraccess, chunkgenerator, random, blockposition, fc);
            }
            // CraftBukkit end
        """);
    }
}
