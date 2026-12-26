package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Long2ObjectMap", """
        import co.aikar.timings.MinecraftTimings;
        import co.aikar.timings.Timing;
        """);
        source.insert("before access Random", """
        import java.util.List;
        """);
        source.insert("before StructureGenerator/a", """
            private final Timing timing = MinecraftTimings.getStructureTiming(this); // Paper
        """);
        source.insert("after StructureGenerator/c", """
            protected Long2ObjectMap<StructureStart> allStructures = new Long2ObjectOpenHashMap(1024); // Paper - Holds ref to structures for every chunk its part of, where as the one above this only holds the vanilla oriented ones.
        """);
        source.insert("tail StructureGenerator/a()", """
            public String getName() { return a(); } // Paper // OBFHELPER
        """);
        source.insert("before StructureGenerator/a(World, int, int, int, int, ChunkSnapshot)/call put", """
                            populateStructure(structurestart); // Paper
        """);
        source.insert("head StructureGenerator/a(World, Random, ChunkCoordIntPair)", """
                timing.startTiming(); // Paper
        """);
        source.insert("after StructureGenerator/a(World, Random, ChunkCoordIntPair)/while_loop", """
                timing.stopTiming(); // Paper
        """);
        source.insert("after StructureGenerator/c(BlockPosition)/modifiers", """
                // Paper start - replace method
                StructureStart structureStart = allStructures.get(ChunkCoordIntPair.asLong(blockposition));
                if (structureStart != null && structureStart.isSizeable() && structureStart.getBoundingBox().contains(blockposition)) {
                    List<StructurePiece> structurePieces = structureStart.getStructurePieces();
                    for (StructurePiece piece : structurePieces) {
                        if (piece.getBoundingBox().contains(blockposition)) {
                            return structureStart;
                        }
                    }
                }

                return null;
                /*
        """);
        source.insert("tail StructureGenerator/c(BlockPosition)", """
                */
        """);
        source.insert("head StructureGenerator/a(World, BlockPosition)", """
                if (this.g == null) return false; // Paper
        """);
        source.insert("before StructureGenerator/a(World, BlockPosition)/call values", """
                // Paper start - Replace method
                StructureStart structureStart = this.allStructures.get(ChunkCoordIntPair.asLong(blockposition));
                return structureStart != null && structureStart.isSizeable() && structureStart.getBoundingBox().contains(blockposition);
                /* // comment out rest
        """);
        source.replace("before StructureGenerator/a(World, BlockPosition)/return [2/2]", "tail StructureGenerator/a(World, BlockPosition)", """
                return true;*/ // Paper end
        """);
        source.replace("StructureGenerator/a(World)/access class", """
                    // Spigot Start
                    if (world.spigotConfig.saveStructureInfo && !this.a().equals( "Mineshaft" )) {
                        this.a = (PersistentStructure) world.a(PersistentStructure.class, this.a());
                    } else {
                        this.a = new PersistentStructure(this.a());
                    }
                    // Spigot End
        """);
        source.insert("before StructureGenerator/a(World)/call put", """
                                        populateStructure(structurestart); // Paper
        """);
        source.insert("after StructureGenerator/a(World)", """

            // Paper start
            private void populateStructure(StructureStart structurestart) {
                for (StructurePiece piece : structurestart.getStructurePieces()) {
                    populateStructure(structurestart, piece.getBoundingBox());
                }
                populateStructure(structurestart, structurestart.getBoundingBox());
            }
            private void populateStructure(StructureStart structurestart, StructureBoundingBox bb) {
                if (bb == null) {
                    return;
                }
                final BaseBlockPosition low = bb.getLowPosition();
                final BaseBlockPosition high = bb.getHighPosition();
                for (int x = low.getX() >> 4, maxX = high.getX() >> 4; x <= maxX; x++) {
                    for (int z = low.getZ() >> 4, maxZ = high.getZ() >> 4; z <= maxZ; z++) {
                        allStructures.put(ChunkCoordIntPair.asLong(x, z), structurestart);
                    }
                }
            }
            // Paper end
        """);
        source.insert("before StructureGenerator/a(World, StructureGenerator, BlockPosition, int, int, int, boolean, int, boolean)/use structuregenerator", """

                                if (!world.getWorldBorder().isChunkInBounds(l2, i3)) { continue; } // Paper

        """);
    }
}
