package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class ServerChunkCacheEdits {

    private ServerChunkCacheEdits() {
    }

    public static void cacheLoadedChunks(final Source source) {
        source.replace("after ServerChunkCache/isChunkLoaded(int, int)", "before ServerChunkCache/getLightEngine()", """
            // CraftBukkit end
            // Paper start
            private static int getChunkCacheKey(int x, int z) {
                return x & 3 | ((z & 3) << 2);
            }

            public void addLoadedChunk(LevelChunk chunk) {
                this.loadedChunkMapSeqLock.acquireWrite();
                try {
                    this.loadedChunkMap.put(chunk.coordinateKey, chunk);
                } finally {
                    this.loadedChunkMapSeqLock.releaseWrite();
                }

                // rewrite cache if we have to
                // we do this since we also cache null chunks
                int cacheKey = getChunkCacheKey(chunk.locX, chunk.locZ);

                this.lastLoadedChunks[cacheKey] = chunk;
            }

            public void removeLoadedChunk(LevelChunk chunk) {
                this.loadedChunkMapSeqLock.acquireWrite();
                try {
                    this.loadedChunkMap.remove(chunk.coordinateKey);
                } finally {
                    this.loadedChunkMapSeqLock.releaseWrite();
                }

                // rewrite cache if we have to
                // we do this since we also cache null chunks
                int cacheKey = getChunkCacheKey(chunk.locX, chunk.locZ);

                LevelChunk cachedChunk = this.lastLoadedChunks[cacheKey];
                if (cachedChunk != null && cachedChunk.coordinateKey == chunk.coordinateKey) {
                    this.lastLoadedChunks[cacheKey] = null;
                }
            }

            public final LevelChunk getChunkAtIfLoadedMainThread(int x, int z) {
                int cacheKey = getChunkCacheKey(x, z);

                LevelChunk cachedChunk = this.lastLoadedChunks[cacheKey];
                if (cachedChunk != null && cachedChunk.locX == x & cachedChunk.locZ == z) {
                    return cachedChunk;
                }

                long chunkKey = ChunkPos.asLong(x, z);

                cachedChunk = this.loadedChunkMap.get(chunkKey);
                // Skipping a null check to avoid extra instructions to improve inline capability
                this.lastLoadedChunks[cacheKey] = cachedChunk;
                return cachedChunk;
            }

            public final LevelChunk getChunkAtIfLoadedMainThreadNoCache(int x, int z) {
                return this.loadedChunkMap.get(ChunkPos.asLong(x, z));
            }

            @Nullable
            public ChunkAccess getChunkAtImmediately(int x, int z) {
                ChunkHolder holder = this.chunkMap.getVisibleChunkIfPresent(ChunkPos.asLong(x, z));
                if (holder == null) {
                    return null;
                }

                return holder.getLastAvailable();
            }

            public <T> void addTicketAtLevel(TicketType<T> ticketType, ChunkPos chunkPos, int ticketLevel, T identifier) {
                this.distanceManager.addTicket(ticketType, chunkPos, ticketLevel, identifier);
            }

            public <T> void removeTicketAtLevel(TicketType<T> ticketType, ChunkPos chunkPos, int ticketLevel, T identifier) {
                this.distanceManager.removeTicket(ticketType, chunkPos, ticketLevel, identifier);
            }

            // "real" get chunk if loaded
            // Note: Partially copied from the getChunkAt method below
            @Nullable
            public LevelChunk getChunkAtIfCachedImmediately(int x, int z) {
                long k = ChunkPos.asLong(x, z);

                // Note: Bypass cache since we need to check ticket level, and to make this MT-Safe

                ChunkHolder playerChunk = this.getVisibleChunkIfPresent(k);
                if (playerChunk == null) {
                    return null;
                }

                return playerChunk.getFullChunkNowUnchecked();
            }

            @Nullable
            public LevelChunk getChunkAtIfLoadedImmediately(int x, int z) {
                long k = ChunkPos.asLong(x, z);

                if (io.papermc.paper.util.TickThread.isTickThread()) { // Paper - rewrite chunk system
                    return this.getChunkAtIfLoadedMainThread(x, z);
                }

                LevelChunk ret = null;
                long readlock;
                do {
                    readlock = this.loadedChunkMapSeqLock.acquireRead();
                    try {
                        ret = this.loadedChunkMap.get(k);
                    } catch (Throwable thr) {
                        if (thr instanceof ThreadDeath) {
                            throw (ThreadDeath)thr;
                        }
                        // re-try, this means a CME occurred...
                        continue;
                    }
                } while (!this.loadedChunkMapSeqLock.tryReleaseRead(readlock));

                return ret;
            }
            // Paper end

        """);
    }
}
