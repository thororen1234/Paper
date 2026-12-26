package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ChunkGenerator/createStructures(IChunkAccess, ChunkGenerator<?>, DefinedStructureManager)/use seededrandom", """
                        // CraftBukkit start
                        if (structuregenerator == WorldGenerator.STRONGHOLD) {
                            synchronized (structuregenerator) {
                                if (structuregenerator.a(chunkgenerator, seededrandom, chunkcoordintpair.x, chunkcoordintpair.z)) {
                                    BiomeBase biomebase = this.getWorldChunkManager().getBiome(new BlockPosition(chunkcoordintpair.d() + 9, 0, chunkcoordintpair.e() + 9));
                                    StructureStart structurestart1 = structuregenerator.a().create(structuregenerator, chunkcoordintpair.x, chunkcoordintpair.z, biomebase, StructureBoundingBox.a(), 0, chunkgenerator.getSeed());

                                    structurestart1.a(this, definedstructuremanager, chunkcoordintpair.x, chunkcoordintpair.z, biomebase);
                                    structurestart = structurestart1.e() ? structurestart1 : StructureStart.a;
                                }
                            }
                        } else
                        // CraftBukkit end
        """);
        source.insert("tail ChunkGenerator", """

            // Spigot start
            public World getWorld() {
                return this.a.getMinecraftWorld();
            }
            // Spigot end
        """);
    }
}
