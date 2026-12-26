package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RegionFileSection/b", "after RegionFileSection/d", """
            protected final LongLinkedOpenHashSet d = new LongLinkedOpenHashSet(); // Paper - private -> protected
        """);
        source.replace("head RegionFileSection/a(BooleanSupplier)", "after RegionFileSection/a(BooleanSupplier)/call u", """
                while (!this.d.isEmpty() && booleansupplier.getAsBoolean()) { // Paper - conflict here to avoid obfhelpers
                    ChunkCoordIntPair chunkcoordintpair = SectionPosition.a(this.d.firstLong()).u(); // Paper - conflict here to avoid obfhelpers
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
        source.replace("before RegionFileSection/a(ChunkCoordIntPair, DynamicOps<T>, T)/return", "after RegionFileSection/a(ChunkCoordIntPair, DynamicOps<T>, T)/access e", """
                            return this.e.apply(() -> { // Paper - decompile fix
        """);
        source.replace("head RegionFileSection/d(ChunkCoordIntPair)", "after RegionFileSection/d(ChunkCoordIntPair)/call a", """
                Dynamic<NBTBase> dynamic = this.a(chunkcoordintpair, DynamicOpsNBT.a); // Paper - conflict here to avoid adding obfhelpers :)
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
                        long j = SectionPosition.a(chunkcoordintpair, i).v(); // Paper - conflict here to avoid obfhelpers
        """);
        source.replace("before RegionFileSection/a(ChunkCoordIntPair)/call contains", "before RegionFileSection/a(ChunkCoordIntPair)/call d", """
                        if (this.d.contains(j)) { // Paper - conflict here to avoid obfhelpers
        """);
        source.insert("tail RegionFileSection", """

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
            }
            // Paper end
        """);
    }
}
