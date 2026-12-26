package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillagePlace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VillagePlace/<init>(File, DataFixer)", """
            private final WorldServer world; // Paper

        """);
        source.insert("head VillagePlace/<init>(File, DataFixer)", """
                // Paper start
                this(file, datafixer, null);
            }
            public VillagePlace(File file, DataFixer datafixer, WorldServer world) {
                // Paper end
        """);
        source.insert("tail VillagePlace/<init>(File, DataFixer)", """
                this.world = world; // Paper
        """);
        source.replace("head VillagePlace/a(BooleanSupplier)/block", "after VillagePlace/a(BooleanSupplier)/use super", """
                // Paper start - async chunk io
                if (this.world == null) {
                    super.a(booleansupplier);
                } else if (!this.world.isSavingDisabled()) { // Paper - only save if saving is enabled
                    //super.a(booleansupplier); // re-implement below
                    // Paper start - target unloading aggressively
                    int queueTarget = Math.min(this.d.size() - 100, (int)(this.d.size() * 0.96));
                    while (!((RegionFileSection)this).d.isEmpty() && (this.d.size() > queueTarget || booleansupplier.getAsBoolean())) {
                        // Paper end
                        ChunkCoordIntPair chunkcoordintpair = SectionPosition.a(((RegionFileSection)this).d.firstLong()).u();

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
        source.replace("head VillagePlace/a(ChunkSection)", "after VillagePlace/a(ChunkSection)/stream", """
                Stream<IBlockData> stream = VillagePlaceType.f(); // Paper - decompile fix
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

                    Boolean ret = com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.waitForIOToComplete(this.world,
                        chunkcoordintpair.x, chunkcoordintpair.z, true, true);

                    if (ret == Boolean.FALSE) {
                        throw new java.io.IOException("See logs for further detail");
                    }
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
