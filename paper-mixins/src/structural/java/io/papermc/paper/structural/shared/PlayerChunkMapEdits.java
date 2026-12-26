package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class PlayerChunkMapEdits {

    private PlayerChunkMapEdits() {
    }

    public static void addPlayerViewDistance(final Source source) {
        source.insert("after PlayerChunkMap/a(int)", """

            public void setViewDistance(EntityPlayer entityplayer, int i) {
                this.setViewDistance(entityplayer, i, true); // Mark sort pending by default so we don't have to remember to do so all the time
            }
        \s\s\s\s
            // Copied from above with minor changes
            public void setViewDistance(EntityPlayer entityplayer, int i, boolean markSort) {
                i = MathHelper.clamp(i, 3, 32);
                int oldViewDistance = entityplayer.getViewDistance();
                if (i != oldViewDistance) {
                    int j = i - oldViewDistance;
        \s\s\s\s\s\s\s\s\s\s\s\s
                    int k = (int) entityplayer.locX >> 4;
                    int l = (int) entityplayer.locZ >> 4;
                    int i1;
                    int j1;

                    if (j > 0) {
                        for (i1 = k - i; i1 <= k + i; ++i1) {
                            for (j1 = l - i; j1 <= l + i; ++j1) {
                                PlayerChunk playerchunk = this.c(i1, j1);

                                if (!playerchunk.d(entityplayer)) {
                                    playerchunk.a(entityplayer);
                                }
                            }
                        }
                    } else {
                        for (i1 = k - oldViewDistance; i1 <= k + oldViewDistance; ++i1) {
                            for (j1 = l - oldViewDistance; j1 <= l + oldViewDistance; ++j1) {
                                if (!this.a(i1, j1, k, l, i)) {
                                    this.c(i1, j1).b(entityplayer);
                                }
                            }
                        }
                        if (markSort) {
                            this.e();
                        }
                    }
                }
            }
            // Paper end
        """);
    }

    public static void saveUnloadingChunks(final Source source) {
        source.insert("before PlayerChunkMap/a(long, PlayerChunk)", """
            // Paper start - async chunk save for unload
            // Note: This is very unsafe to call if the chunk is still in use.
            // This is also modeled after PlayerChunkMap#saveChunk(IChunkAccess, boolean), with the intentional difference being
            // serializing the chunk is left to a worker thread.
            private void asyncSave(IChunkAccess chunk) {
                ChunkCoordIntPair chunkPos = chunk.getPos();
                NBTTagCompound poiData;
                try (Timing ignored = this.world.timings.chunkUnloadPOISerialization.startTiming()) {
                    poiData = this.getVillagePlace().getData(chunk.getPos());
                }

                com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(this.world, chunkPos.x, chunkPos.z,
                    poiData, null, com.destroystokyo.paper.io.PrioritizedTaskQueue.LOW_PRIORITY);

                if (!chunk.isNeedsSaving()) {
                    return;
                }

                ChunkStatus chunkstatus = chunk.getChunkStatus();

                // Copied from PlayerChunkMap#saveChunk(IChunkAccess, boolean)
                if (chunkstatus.getType() != ChunkStatus.Type.LEVELCHUNK) {
                    try (co.aikar.timings.Timing ignored1 = this.world.timings.chunkSaveOverwriteCheck.startTiming()) { // Paper
                        // Paper start - Optimize save by using status cache
                        try {
                            ChunkStatus statusOnDisk = this.getChunkStatusOnDisk(chunkPos);
                            if (statusOnDisk != null && statusOnDisk.getType() == ChunkStatus.Type.LEVELCHUNK) {
                                // Paper end
                                return;
                            }

                            if (chunkstatus == ChunkStatus.EMPTY && chunk.h().values().stream().noneMatch(StructureStart::e)) {
                                return;
                            }
                        } catch (IOException ex) {
                            ex.printStackTrace();
                            return;
                        }
                    }
                }

                ChunkRegionLoader.AsyncSaveData asyncSaveData;
                try (Timing ignored = this.world.timings.chunkUnloadPrepareSave.startTiming()) {
                    asyncSaveData = ChunkRegionLoader.getAsyncSaveData(this.world, chunk);
                }

                this.world.asyncChunkTaskManager.scheduleChunkSave(chunkPos.x, chunkPos.z, com.destroystokyo.paper.io.PrioritizedTaskQueue.LOW_PRIORITY,
                    asyncSaveData, chunk);

                chunk.setLastSaved(this.world.getTime());
                chunk.setNeedsSaving(false);
            }
            // Paper end

        """);
    }

    public static void sortByDistance(final Source source) {
        source.insert("tail PlayerChunkMap", """

            // CraftBukkit start - Sorter to load nearby chunks first
            private static class ChunkCoordComparator implements java.util.Comparator<ChunkCoordIntPair> {
                private int x;
                private int z;

                public ChunkCoordComparator (EntityPlayer entityplayer) {
                    x = (int) entityplayer.locX >> 4;
                    z = (int) entityplayer.locZ >> 4;
                }

                public int compare(ChunkCoordIntPair a, ChunkCoordIntPair b) {
                    if (a.equals(b)) {
                        return 0;
                    }

                    // Subtract current position to set center point
                    int ax = a.x - this.x;
                    int az = a.z - this.z;
                    int bx = b.x - this.x;
                    int bz = b.z - this.z;

                    int result = ((ax - bx) * (ax + bx)) + ((az - bz) * (az + bz));
                    if (result != 0) {
                        return result;
                    }

                    if (ax < 0) {
                        if (bx < 0) {
                            return bz - az;
                        } else {
                            return -1;
                        }
                    } else {
                        if (bx < 0) {
                            return 1;
                        } else {
                            return az - bz;
                        }
                    }
                }
            }
            // CraftBukkit end

            // Paper start - Player view distance API
            public void updateViewDistance(EntityPlayer player, int toSet) {
                final int oldViewDistance = player.getViewDistance();

                int viewDistance = MathHelper.clamp(toSet, 3, 32);
                if (toSet < 0) {
                    viewDistance = -1;
                }
                if (viewDistance != oldViewDistance) {
                    // Order matters
                    this.setViewDistance(player, viewDistance);
                    player.setViewDistance(viewDistance);
                }
            }
            // Paper end
        """);
    }
}
