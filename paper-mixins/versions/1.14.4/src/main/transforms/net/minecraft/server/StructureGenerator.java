package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StructureGenerator/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettingsDefault>, BlockPosition, int, boolean)/call b", """
                                        if (!world.getWorldBorder().isChunkInBounds(chunkcoordintpair.x, chunkcoordintpair.z)) { continue; } // Paper
        """);
        source.replace("after StructureGenerator/a(GeneratorAccess, int, int)/k", "before StructureGenerator/a(GeneratorAccess, int, int)/call a", """
                    IChunkAccess ichunkaccess1 = generatoraccess.getChunkAt(ChunkCoordIntPair.getX(k), ChunkCoordIntPair.getZ(k), ChunkStatus.STRUCTURE_STARTS, false); // CraftBukkit - don't load chunks
        """);
    }
}
