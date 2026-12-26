package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village.poi;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillagePlace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access server", """
        import net.minecraft.nbt.NBTTagCompound;
        """);
        source.insert("after access server", """
        import net.minecraft.server.level.WorldServer;
        """);
        source.insert("before VillagePlace/<init>(File, DataFixer, boolean)", """
            private final WorldServer world; // Paper

        """);
        source.insert("head VillagePlace/<init>(File, DataFixer, boolean)", """
                // Paper start - add world parameter
                this(file, datafixer, flag, null);
            }
            public VillagePlace(File file, DataFixer datafixer, boolean flag, WorldServer world) {
        """);
        source.insert("tail VillagePlace/<init>(File, DataFixer, boolean)", """
                this.world = world;
                // Paper end - add world parameter
        """);
        source.insert("before VillagePlace/a(BlockPosition)", """
            public void remove(BlockPosition blockposition) { this.a(blockposition); } // Paper - OBFHELPER
        """);
        source.insert("before VillagePlace/a(BlockPosition, Predicate<VillagePlaceType>)", """
            public final boolean test(BlockPosition blockposition, Predicate<VillagePlaceType> predicate) { return this.a(blockposition, predicate); } // Paper - OBFHELPER
        """);
        source.replace("head VillagePlace/a(BooleanSupplier)/block", "after VillagePlace/a(BooleanSupplier)/use super", """
                // Paper start - async chunk io
                if (this.world == null) {
                    super.a(booleansupplier);
                } else {
                    //super.a(booleansupplier); // re-implement below
                    while (!((RegionFileSection)this).d.isEmpty() && booleansupplier.getAsBoolean()) {
                        ChunkCoordIntPair chunkcoordintpair = SectionPosition.a(((RegionFileSection)this).d.firstLong()).r();

                        NBTTagCompound data;
                        try (co.aikar.timings.Timing ignored1 = this.world.timings.poiSaveDataSerialization.startTiming()) {
                            data = this.getData(chunkcoordintpair);
                        }
                        com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(this.world,
                            chunkcoordintpair.x, chunkcoordintpair.z, data, null, com.destroystokyo.paper.io.PrioritizedTaskQueue.LOW_PRIORITY);
                    }
                }
                // Paper end
        """);
        source.replace("head VillagePlace/a(ChunkSection)", "after VillagePlace/a(ChunkSection)/set", """
                Set<IBlockData> set = VillagePlaceType.x; // Paper - decompile error
        """);
        source.replace("before VillagePlace/a(ChunkSection)/call getClass", "before VillagePlace/a(ChunkSection)/return", """
                //set.getClass(); // Paper - decompile error
        """);
        source.replace("VillagePlace/a(IWorldReader, BlockPosition, int)/call orElse", """
                    return !(Boolean) (pair.getSecond()).map(VillagePlaceSection::a).orElse(false); // Paper - decompile fix
        """);
        source.insert("before VillagePlace/Occupancy", """
            // Paper start - Asynchronous chunk io
            @javax.annotation.Nullable
            @Override
            public NBTTagCompound read(ChunkCoordIntPair chunkcoordintpair) throws java.io.IOException {
                if (this.world != null && Thread.currentThread() != com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE) {
                    NBTTagCompound ret = com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE
                        .loadChunkDataAsyncFuture(this.world, chunkcoordintpair.x, chunkcoordintpair.z, com.destroystokyo.paper.io.IOUtil.getPriorityForCurrentThread(),
                            true, false, true).join().poiData;

                    if (ret == com.destroystokyo.paper.io.PaperFileIOThread.FAILURE_VALUE) {
                        throw new java.io.IOException("See logs for further detail");
                    }
                    return ret;
                }
                return super.read(chunkcoordintpair);
            }

            @Override
            public void write(ChunkCoordIntPair chunkcoordintpair, NBTTagCompound nbttagcompound) throws java.io.IOException {
                if (this.world != null && Thread.currentThread() != com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE) {
                    com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(
                        this.world, chunkcoordintpair.x, chunkcoordintpair.z, nbttagcompound, null,
                        com.destroystokyo.paper.io.IOUtil.getPriorityForCurrentThread());
                    return;
                }
                super.write(chunkcoordintpair, nbttagcompound);
            }
            // Paper end

        """);
        source.replace("before VillagePlace/Occupancy/<init>(Predicate)", "head VillagePlace/Occupancy/<init>(Predicate)", """
                private Occupancy(Predicate<? super VillagePlaceRecord> predicate) { // Paper - decompile fix
        """);
    }
}
