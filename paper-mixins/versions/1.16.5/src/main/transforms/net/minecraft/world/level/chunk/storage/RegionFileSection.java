package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RegionFileSection", "head RegionFileSection", """
        public class RegionFileSection<R> extends RegionFileCache implements AutoCloseable { // Paper - nuke IOWorker
        """);
        source.replace("RegionFileSection/b", """
            // Paper - nuke IOWorker
        """);
        source.replace("after RegionFileSection/c", "after RegionFileSection/d", """
            public final LongLinkedOpenHashSet d = new LongLinkedOpenHashSet(); // Paper - private -> public
        """);
        source.insert("head RegionFileSection/<init>(File, Function<Runnable, Codec<R>>, Function<Runnable, R>, DataFixer, DataFixTypes, boolean)", """
                super(file, flag); // Paper - nuke IOWorker
        """);
        source.replace("before RegionFileSection/<init>(File, Function<Runnable, Codec<R>>, Function<Runnable, R>, DataFixer, DataFixTypes, boolean)/new IOWorker", "tail RegionFileSection/<init>(File, Function<Runnable, Codec<R>>, Function<Runnable, R>, DataFixer, DataFixTypes, boolean)", """
                //this.b = new IOWorker(file, flag, file.getName()); // Paper - nuke IOWorker
        """);
        source.replace("RegionFileSection/a(BooleanSupplier)/call r", """
                    ChunkCoordIntPair chunkcoordintpair = SectionPosition.a(this.d.firstLong()).r(); // Paper - conflict here to avoid obfhelpers
        """);
        source.replace("head RegionFileSection/b(ChunkCoordIntPair)", "tail RegionFileSection/b(ChunkCoordIntPair)", """
                // Paper start - load data in function
                this.loadInData(chunkcoordintpair, this.c(chunkcoordintpair));
            }
            public void loadInData(ChunkCoordIntPair chunkPos, NBTTagCompound compound) {
                this.a(chunkPos, DynamicOpsNBT.a, compound);
                // Paper end
        """);
        source.replace("RegionFileSection/c(ChunkCoordIntPair)/call a", """
                    return this.read(chunkcoordintpair); // Paper - nuke IOWorker
        """);
        source.replace("head RegionFileSection/d(ChunkCoordIntPair)", "after RegionFileSection/d(ChunkCoordIntPair)/dynamic", """
                Dynamic<NBTBase> dynamic = this.a(chunkcoordintpair, DynamicOpsNBT.a); // Paper - conflict here to avoid adding obfhelpers :)
        """);
        source.replace("after RegionFileSection/d(ChunkCoordIntPair)/instance_of", "after RegionFileSection/d(ChunkCoordIntPair)/access b", """
                    try { this.write(chunkcoordintpair, (NBTTagCompound) nbtbase); } catch (IOException ioexception) { RegionFileSection.LOGGER.error("Error writing data to disk", ioexception); } // Paper - nuke IOWorker // TODO make this write async
        """);
        source.insert("after RegionFileSection/d(ChunkCoordIntPair)", """

            // Paper start - internal get data function, copied from above
            private NBTTagCompound getDataInternal(ChunkCoordIntPair chunkcoordintpair) {
                Dynamic<NBTBase> dynamic = this.a(chunkcoordintpair, DynamicOpsNBT.a);
                NBTBase nbtbase = (NBTBase) dynamic.getValue();

                if (nbtbase instanceof NBTTagCompound) {
                    return (NBTTagCompound)nbtbase;
                } else {
                    RegionFileSection.LOGGER.error("Expected compound tag, got {}", nbtbase);
                }
                return null;
            }
            // Paper end
        """);
        source.replace("after RegionFileSection/a(ChunkCoordIntPair)/i", "after RegionFileSection/a(ChunkCoordIntPair)/j", """
                        long j = SectionPosition.a(chunkcoordintpair, i).s();  // Paper - conflict here to avoid obfhelpers
        """);
        source.replace("before RegionFileSection/a(ChunkCoordIntPair)/call contains", "before RegionFileSection/a(ChunkCoordIntPair)/call d", """
                        if (this.d.contains(j)) { // Paper - conflict here to avoid obfhelpers
        """);
        source.replace("before RegionFileSection/close()", "tail RegionFileSection/close()", """
        //    Paper start - nuke IOWorker
        //    public void close() throws IOException {
        //        this.b.close();
        //    }
        //    Paper end

            // Paper start - get data function
            public NBTTagCompound getData(ChunkCoordIntPair chunkcoordintpair) {
                // Note: Copied from above
                // This is checking if the data exists, then it builds it later in getDataInternal(ChunkCoordIntPair)
                if (!this.d.isEmpty()) {
                    for (int i = 0; i < 16; ++i) {
                        long j = SectionPosition.a(chunkcoordintpair, i).s();

                        if (this.d.contains(j)) {
                            return this.getDataInternal(chunkcoordintpair);
                        }
                    }
                }
                return null;
        """);
        source.insert("tail RegionFileSection", """
            // Paper end
        """);
    }
}
