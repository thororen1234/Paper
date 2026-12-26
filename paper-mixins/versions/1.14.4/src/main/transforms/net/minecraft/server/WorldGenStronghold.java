package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenStronghold implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldGenStronghold/a [1/2]", """
            /* // Paper start - no shared state
        """);
        source.insert("after WorldGenStronghold/aU", """
             */
        """);
        source.insert("after WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/i", """
                // Paper start
                /*
        """);
        source.insert("after WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/if [1/3]", """
                */
                final World world = chunkgenerator.getWorld();
        """);
        source.replace("before WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/logical_complement", "before WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/call a", """
                synchronized (world.stuctureLock) {
                if ( world.strongholdCoords == null) {
        """);
        source.replace("after WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/call a", "after WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/if [2/3]", """
                  // this.a = true;
                }}
                // Paper end
        """);
        source.replace("before WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/array_type", "before WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/k", """
                ChunkCoordIntPair[] achunkcoordintpair = world.strongholdCoords; // Paper
        """);
        source.insert("head WorldGenStronghold/d()", """
                /* // Paper
        """);
        source.insert("tail WorldGenStronghold/d()", """
                 */ // Paper
        """);
        source.insert("before WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettingsDefault>, BlockPosition, int, boolean)", """

        """);
        source.replace("WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettingsDefault>, BlockPosition, int, boolean)/i", """
            public synchronized BlockPosition getNearestGeneratedFeature(World world, ChunkGenerator<? extends GeneratorSettingsDefault> chunkgenerator, BlockPosition blockposition, int i, boolean flag) { // CraftBukkit - synchronized
        """);
        source.insert("before WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettingsDefault>, BlockPosition, int, boolean)/not_equal_to", """
                    // Paper start - no shared state
                    /*
        """);
        source.insert("after WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettingsDefault>, BlockPosition, int, boolean)/if [2/4]", """
                     */
        """);
        source.replace("before WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettingsDefault>, BlockPosition, int, boolean)/if [3/5]", "after WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettingsDefault>, BlockPosition, int, boolean)/boolean_literal", """
                    synchronized (world.stuctureLock) {
                        if ( world.strongholdCoords == null) {
                            this.a(chunkgenerator);
                            //this.a = true;
                        }
        """);
        source.insert("after WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettingsDefault>, BlockPosition, int, boolean)/if [3/4]", """
                    // Paper end
        """);
        source.replace("after WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettingsDefault>, BlockPosition, int, boolean)/d0", "before WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettingsDefault>, BlockPosition, int, boolean)/j", """
                    ChunkCoordIntPair[] achunkcoordintpair = world.strongholdCoords; // Paper
        """);
        source.replace("head WorldGenStronghold/a(ChunkGenerator<?>)", "before WorldGenStronghold/a(ChunkGenerator<?>)/list", """
                //this.aU = chunkgenerator.getSeed(); // Paper
        """);
        source.replace("before WorldGenStronghold/a(ChunkGenerator<?>)/new_array", "before WorldGenStronghold/a(ChunkGenerator<?>)/l", """
                ChunkCoordIntPair[] strongholdCoords = chunkgenerator.getWorld().strongholdCoords = new ChunkCoordIntPair[j]; // Paper
        """);
        source.replace("after WorldGenStronghold/a(ChunkGenerator<?>)/l", "after WorldGenStronghold/a(ChunkGenerator<?>)/iterator1", """
                Iterator iterator1 = chunkgenerator.getWorld().strongholdStuctures.iterator(); // Paper
        """);
        source.replace("before WorldGenStronghold/a(ChunkGenerator<?>)/if [2/6]", "after WorldGenStronghold/a(ChunkGenerator<?>)/postfix_increment", """
                    if (l < strongholdCoords.length) { // Paper
                        strongholdCoords[l++] = new ChunkCoordIntPair(structurestart.f(), structurestart.g()); // Paper
        """);
        source.replace("before WorldGenStronghold/a(ChunkGenerator<?>)/if [3/6]", "before WorldGenStronghold/a(ChunkGenerator<?>)/j1", """
                if (l < strongholdCoords.length) { // Paper
        """);
        source.replace("WorldGenStronghold/a(ChunkGenerator<?>)/l1", """
                    for (int l1 = 0; l1 < strongholdCoords.length; ++l1) { // Paper
        """);
        source.replace("after WorldGenStronghold/a(ChunkGenerator<?>)/greater_than_equal", "tail WorldGenStronghold/a(ChunkGenerator<?>)/block [9/10]", """
                            strongholdCoords[l1] = new ChunkCoordIntPair(i2, j2); // Paper
        """);
        source.replace("WorldGenStronghold/a(ChunkGenerator<?>)/call min", """
                            k = Math.min(k, strongholdCoords.length - l1);
        """);
        source.replace("before WorldGenStronghold/a/a(ChunkGenerator<?>, DefinedStructureManager, int, int, BiomeBase)/call k", "tail WorldGenStronghold/a/a(ChunkGenerator<?>, DefinedStructureManager, int, int, BiomeBase)", """
                    chunkgenerator.getWorld().strongholdStuctures.add(this); // Paper - this worries me, this is never cleared, even in vanilla (world seed never changes "world", and that appears to be the only relevant world)
        """);
    }
}
