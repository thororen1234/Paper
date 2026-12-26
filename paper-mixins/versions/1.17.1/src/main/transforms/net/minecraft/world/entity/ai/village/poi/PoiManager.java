package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village.poi;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PoiManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PoiManager/loadedChunks", """
            public final net.minecraft.server.level.ServerLevel world; // Paper // Paper public
        """);
        source.insert("after PoiManager/<init>(File, DataFixer, boolean, LevelHeightAccessor)/call super", """
                this.world = (net.minecraft.server.level.ServerLevel)world; // Paper
        """);
        source.replace("head PoiManager/find(Predicate<PoiType>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)", "tail PoiManager/find(Predicate<PoiType>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                BlockPos ret = io.papermc.paper.util.PoiAccess.findAnyPoiPosition(this, typePredicate, posPredicate, pos, radius, occupationStatus, false);
                return Optional.ofNullable(ret);
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/findClosest(Predicate<PoiType>, BlockPos, int, PoiManager.Occupancy)", "tail PoiManager/findClosest(Predicate<PoiType>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                BlockPos ret = io.papermc.paper.util.PoiAccess.findClosestPoiDataPosition(this, typePredicate, null, pos, radius, radius*radius, occupationStatus, false);
                return Optional.ofNullable(ret);
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/findClosest(Predicate<PoiType>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)", "tail PoiManager/findClosest(Predicate<PoiType>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                BlockPos ret = io.papermc.paper.util.PoiAccess.findClosestPoiDataPosition(this, predicate, predicate2, blockPos, i, i*i, occupancy, false);
                return Optional.ofNullable(ret);
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/take(Predicate<PoiType>, Predicate<BlockPos>, BlockPos, int)", "tail PoiManager/take(Predicate<PoiType>, Predicate<BlockPos>, BlockPos, int)", """
                // Paper start - re-route to faster logic
                PoiRecord ret = io.papermc.paper.util.PoiAccess.findAnyPoiRecord(
                    this, typePredicate, positionPredicate, pos, radius, PoiManager.Occupancy.HAS_SPACE, false
                );
                if (ret == null) {
                    return Optional.empty();
                }
                ret.acquireTicket();
                return Optional.of(ret.getPos());
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/getRandom(Predicate<PoiType>, Predicate<BlockPos>, PoiManager.Occupancy, BlockPos, int, Random)", "tail PoiManager/getRandom(Predicate<PoiType>, Predicate<BlockPos>, PoiManager.Occupancy, BlockPos, int, Random)", """
                // Paper start - re-route to faster logic
                List<PoiRecord> list = new java.util.ArrayList<>();
                io.papermc.paper.util.PoiAccess.findAnyPoiRecords(
                    this, typePredicate, positionPredicate, pos, radius, occupationStatus, false, Integer.MAX_VALUE, list
                );

                // the old method shuffled the list and then tried to find the first element in it that
                // matched positionPredicate, however we moved positionPredicate into the poi search. This means we can avoid a
                // shuffle entirely, and just pick a random element from list
                if (list.isEmpty()) {
                    return Optional.empty();
                }

                return Optional.of(list.get(random.nextInt(list.size())).getPos());
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/tick(BooleanSupplier)/block", "after PoiManager/tick(BooleanSupplier)/call tick", """
                // Paper start - async chunk io
                while (!this.dirty.isEmpty() && shouldKeepTicking.getAsBoolean()) {
                    ChunkPos chunkcoordintpair = SectionPos.of(this.dirty.firstLong()).chunk();

                    net.minecraft.nbt.CompoundTag data;
                    try (co.aikar.timings.Timing ignored1 = this.world.timings.poiSaveDataSerialization.startTiming()) {
                        data = this.getData(chunkcoordintpair);
                    }
                    com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(this.world,
                        chunkcoordintpair.x, chunkcoordintpair.z, data, null, com.destroystokyo.paper.io.PrioritizedTaskQueue.NORMAL_PRIORITY);
                }
                // Paper end
        """);
        source.insert("before PoiManager/Occupancy", """
            // Paper start - Asynchronous chunk io
            @javax.annotation.Nullable
            @Override
            public net.minecraft.nbt.CompoundTag read(ChunkPos chunkcoordintpair) throws java.io.IOException {
                if (this.world != null && Thread.currentThread() != com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE) {
                    net.minecraft.nbt.CompoundTag ret = com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE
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
            public void write(ChunkPos chunkcoordintpair, net.minecraft.nbt.CompoundTag nbttagcompound) throws java.io.IOException {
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
    }
}
