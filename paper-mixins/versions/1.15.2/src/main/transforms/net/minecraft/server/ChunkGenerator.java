package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ChunkGenerator/createStructures(BiomeManager, IChunkAccess, ChunkGenerator<?>, DefinedStructureManager)/use seededrandom", """
                        // CraftBukkit start
                        if (structuregenerator == WorldGenerator.STRONGHOLD) {
                            synchronized (structuregenerator) {
                                if (structuregenerator.a(biomemanager, chunkgenerator, seededrandom, chunkcoordintpair.x, chunkcoordintpair.z, biomebase)) {
                                    StructureStart structurestart2 = structuregenerator.a().create(structuregenerator, chunkcoordintpair.x, chunkcoordintpair.z, StructureBoundingBox.a(), i, chunkgenerator.getSeed());

                                    structurestart2.a(this, definedstructuremanager, chunkcoordintpair.x, chunkcoordintpair.z, biomebase);
                                    structurestart1 = structurestart2.e() ? structurestart2 : StructureStart.a;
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
