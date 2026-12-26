package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RegionFileSection", "head RegionFileSection", """
        public class RegionFileSection<R extends MinecraftSerializable> extends RegionFileCache implements AutoCloseable { // Paper - nuke IOWorker
        """);
        source.replace("RegionFileSection/b", """
        //    private final IOWorker b;
        """);
        source.replace("after RegionFileSection/c", "after RegionFileSection/d", """
            protected final LongLinkedOpenHashSet d = new LongLinkedOpenHashSet(); // Paper - private -> protected
        """);
        source.insert("head RegionFileSection/<init>(File, BiFunction<Runnable, Dynamic<?>, R>, Function<Runnable, R>, DataFixer, DataFixTypes)", """
                super(file); // Paper - nuke IOWorker
        """);
        source.replace("before RegionFileSection/<init>(File, BiFunction<Runnable, Dynamic<?>, R>, Function<Runnable, R>, DataFixer, DataFixTypes)/new IOWorker", "tail RegionFileSection/<init>(File, BiFunction<Runnable, Dynamic<?>, R>, Function<Runnable, R>, DataFixer, DataFixTypes)", """
        //        this.b = new IOWorker(new RegionFileCache(file), file.getName()); // Paper - nuke IOWorker
        """);
        source.replace("head RegionFileSection/a(BooleanSupplier)", "after RegionFileSection/a(BooleanSupplier)/call u", """
                while (!this.d.isEmpty() && booleansupplier.getAsBoolean()) { // Paper - conflict here to avoid obfhelpers
                    ChunkCoordIntPair chunkcoordintpair = SectionPosition.a(this.d.firstLong()).u(); // Paper - conflict here to avoid obfhelpers
        """);
        source.replace("after RegionFileSection/c(long)/i", "tail RegionFileSection/c(long)", """
                return this.c.getOrDefault(i, Optional.empty()); // Paper
        """);
        source.insert("before RegionFileSection/d(long)", """
            protected final Optional<R> getSection(long i) { return d(i); } // Paper - OBFHELPER
        """);
        source.replace("head RegionFileSection/d(long)", "tail RegionFileSection/d(long)", """
                // Paper start - replace method - never load POI data sync, we load this in chunk load already, reduce ops
                // If it's an unloaded chunk, well too bad.
                return this.c(i);
                // Paper end
        """);
        source.replace("RegionFileSection/e(long)/call get", """
                    return optional.get(); // Paper - decompile fix
        """);
        source.replace("before RegionFileSection/e(long)/r0", "before RegionFileSection/e(long)/call a", """
                    R r0 =  this.f.apply(() -> { // Paper - decompile fix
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
        source.replace("after RegionFileSection/a(ChunkCoordIntPair, DynamicOps<T>, T)/i", "after RegionFileSection/a(ChunkCoordIntPair, DynamicOps<T>, T)/call empty", """
                        //this.c.put(SectionPosition.a(chunkcoordintpair, i).v(), Optional.empty()); // Paper - NO!!!
        """);
        source.replace("before RegionFileSection/a(ChunkCoordIntPair, DynamicOps<T>, T)/return", "after RegionFileSection/a(ChunkCoordIntPair, DynamicOps<T>, T)/access e", """
                            return this.e.apply(() -> { // Paper - decompile fix
        """);
        source.replace("before RegionFileSection/a(ChunkCoordIntPair, DynamicOps<T>, T)/call put [2/2]", "before RegionFileSection/a(ChunkCoordIntPair, DynamicOps<T>, T)/call ifPresent", """
                        if (optional.isPresent()) this.c.put(i1, optional); // Paper - NO!!!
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
        source.replace("RegionFileSection/a(long)/call a", """
                    //RegionFileSection.LOGGER.warn("No data for position: {}", SectionPosition.a(i)); // Paper - hush
        """);
        source.replace("after RegionFileSection/a(ChunkCoordIntPair)/i", "after RegionFileSection/a(ChunkCoordIntPair)/j", """
                        long j = SectionPosition.a(chunkcoordintpair, i).v(); // Paper - conflict here to avoid obfhelpers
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
                        long j = SectionPosition.a(chunkcoordintpair, i).v();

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
