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
        source.insert("before StructureGenerator/a", """
            private final Timing timing = MinecraftTimings.getStructureTiming(this); // Paper
        """);
        source.insert("tail StructureGenerator/a()", """
            public String getName() { return a(); } // Paper // OBF HELPER
        """);
        source.insert("head StructureGenerator/a(World, Random, ChunkCoordIntPair)", """
                timing.startTiming(); // Paper
        """);
        source.insert("after StructureGenerator/a(World, Random, ChunkCoordIntPair)/while_loop", """
                timing.stopTiming(); // Paper
        """);
        source.insert("head StructureGenerator/b(BlockPosition)", """
                if (this.g == null) return false; // Paper
        """);
        source.insert("head StructureGenerator/a(World, BlockPosition)", """
                if (this.g == null) return false; // Paper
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
        source.insert("before StructureGenerator/a(World, StructureGenerator, BlockPosition, int, int, int, boolean, int, boolean)/use structuregenerator", """

                                if (!world.getWorldBorder().isChunkInBounds(l2, i3)) { continue; } // Paper

        """);
    }
}
