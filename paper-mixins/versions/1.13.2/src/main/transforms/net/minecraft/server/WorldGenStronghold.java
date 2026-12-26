package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenStronghold implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WorldGenStronghold/b", "after WorldGenStronghold/d", """
            // Paper start - no shared state
            //private boolean b;
            //private ChunkCoordIntPair[] c;
            //private long d;
            // Paper end
        """);
        source.replace("head WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)", "before WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/call c", """
                // Paper start
                /*if (this.d != chunkgenerator.getSeed()) {
        """);
        source.replace("after WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/call c", "after WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/if [1/3]", """
                }*/
        """);
        source.replace("before WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/logical_complement", "before WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/call a", """
                synchronized (chunkgenerator.getWorld().strongholdInit) {
                if (chunkgenerator.getWorld().strongholdInit.compareAndSet(false, true)) { // Paper
        """);
        source.replace("after WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/call a", "after WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/if [2/3]", """
                    //this.b = true;
                }} // Paper
                // Paper end
        """);
        source.replace("before WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/array_type", "before WorldGenStronghold/a(ChunkGenerator<?>, Random, int, int)/k", """
                ChunkCoordIntPair[] achunkcoordintpair = chunkgenerator.getWorld().strongholdCoords; // Paper
        """);
        source.replace("head WorldGenStronghold/c()", "tail WorldGenStronghold/c()", """
                //this.b = false; // Paper
                //this.c = null; // Paper
        """);
        source.replace("before WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettings>, BlockPosition, int, boolean)/not_equal_to", "after WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettings>, BlockPosition, int, boolean)/if [2/4]", """
                    // Paper start
                /*if (this.d != chunkgenerator.getSeed()) {
                    this.c();
                }*/
        """);
        source.replace("before WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettings>, BlockPosition, int, boolean)/if [3/5]", "after WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettings>, BlockPosition, int, boolean)/if [3/4]", """
                    synchronized (chunkgenerator.getWorld().strongholdInit) {
                        if (chunkgenerator.getWorld().strongholdInit.compareAndSet(false, true)) { // Paper
                            this.a(chunkgenerator);
                            //this.b = true;
                        }} // Paper
                    // Paper end
        """);
        source.insert("after WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettings>, BlockPosition, int, boolean)/d0", """
                    // Paper start
                    /*
        """);
        source.replace("after WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettings>, BlockPosition, int, boolean)/k", "after WorldGenStronghold/getNearestGeneratedFeature(World, ChunkGenerator<? extends GeneratorSettings>, BlockPosition, int, boolean)/array_access", """
                    */
                    for (ChunkCoordIntPair chunkcoordintpair : world.strongholdCoords) {
                        // Paper end
        """);
        source.replace("head WorldGenStronghold/a(ChunkGenerator<?>)", "before WorldGenStronghold/a(ChunkGenerator<?>)/list", """
                //this.d = chunkgenerator.getSeed(); // Paper
        """);
        source.replace("before WorldGenStronghold/a(ChunkGenerator<?>)/new_array", "before WorldGenStronghold/a(ChunkGenerator<?>)/l", """
                ChunkCoordIntPair[] strongholdCoords = chunkgenerator.getWorld().strongholdCoords = new ChunkCoordIntPair[j]; // Paper
        """);
        source.replace("before WorldGenStronghold/a(ChunkGenerator<?>)/if [2/6]", "after WorldGenStronghold/a(ChunkGenerator<?>)/postfix_increment", """
                        if (l < strongholdCoords.length) { // Paper
                            strongholdCoords[l++] = new ChunkCoordIntPair(structurestart.e(), structurestart.f()); // Paper
        """);
        source.replace("before WorldGenStronghold/a(ChunkGenerator<?>)/if [3/6]", "before WorldGenStronghold/a(ChunkGenerator<?>)/j1", """
                if (i1 < strongholdCoords.length) { // Paper
        """);
        source.replace("WorldGenStronghold/a(ChunkGenerator<?>)/l1", """
                    for (int l1 = 0; l1 < strongholdCoords.length; ++l1) { // Paper
        """);
        source.replace("after WorldGenStronghold/a(ChunkGenerator<?>)/greater_than_equal", "tail WorldGenStronghold/a(ChunkGenerator<?>)/block [10/11]", """
                            strongholdCoords[l1] = new ChunkCoordIntPair(i2, j2); // Paper
        """);
        source.replace("WorldGenStronghold/a(ChunkGenerator<?>)/call min", """
                            k = Math.min(k, strongholdCoords.length - l1); // Paper
        """);
    }
}
