package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.insert("after use com", """
        import it.unimi.dsi.fastutil.objects.ObjectArrayList; // Paper
        """);
        source.insert("after access feature", """
        import net.minecraft.world.level.levelgen.structure.StructurePiece;
        """);
        source.replace("StructureManager/a", """
            private final GeneratorAccess a; public GeneratorAccess getLevel() { return a; } // Paper - OBFHELPER
        """);
        source.insert("before StructureManager/a(SectionPosition, StructureGenerator<?>, IStructureAccess)", """
            // Paper start - remove structure streams
            public java.util.List<StructureStart<?>> getFeatureStarts(SectionPosition sectionPosition, StructureGenerator<?> structureGenerator) {
                java.util.List<StructureStart<?>> list = new ObjectArrayList<>();
                for (Long curLong: getLevel().getChunkAt(sectionPosition.a(), sectionPosition.c(), ChunkStatus.STRUCTURE_REFERENCES).b(structureGenerator)) {
                    SectionPosition sectionPosition1 = SectionPosition.a(new ChunkCoordIntPair(curLong), 0);
                    StructureStart<?> structurestart = a(sectionPosition1, structureGenerator, getLevel().getChunkAt(sectionPosition1.a(), sectionPosition1.c(), ChunkStatus.STRUCTURE_STARTS));
                    if (structurestart != null && structurestart.e()) {
                        list.add(structurestart);
                    }
                }
                return list;
            }
            // Paper end

        """);
        source.replace("head StructureManager/a(BlockPosition, boolean, StructureGenerator<?>)", "tail StructureManager/a(BlockPosition, boolean, StructureGenerator<?>)", """
                // Paper start - remove structure streams
                for (StructureStart<?> structurestart : getFeatureStarts(SectionPosition.a(blockposition), structuregenerator)) {
                    if (structurestart.c().b(blockposition)) {
                        if (!flag) {
                            return structurestart;
                        }
                        for (StructurePiece structurepiece : structurestart.d()) {
                            if (structurepiece.g().b(blockposition)) {
                                return structurestart;
                            }
                        }
                    }
                }
                return StructureStart.a;
                // Paper end
        """);
        source.insert("tail StructureManager", """

            // Spigot start
            public World getWorld() {
                return this.a.getMinecraftWorld();
            }
            // Spigot end
        """);
    }
}
