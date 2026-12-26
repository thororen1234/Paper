package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProviderServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import com.destroystokyo.paper.PaperConfig;
        """);
        source.insert("after use javax", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("after access Logger", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.chunkio.ChunkIOExecutor;
        import org.bukkit.event.world.ChunkUnloadEvent;
        // CraftBukkit end
        """);
        source.replace("ChunkProviderServer/chunks", """
            // Paper start - chunk save stats
            private long lastQueuedSaves = 0L; // Paper
            private long lastProcessedSaves = 0L; // Paper
            private long lastSaveStatPrinted = System.currentTimeMillis();
            // Paper end
            // Paper start
            protected Chunk lastChunkByPos = null;
            public Long2ObjectOpenHashMap<Chunk> chunks = new Long2ObjectOpenHashMap<Chunk>(8192) {

                @Override
                public Chunk get(long key) {
                    if (lastChunkByPos != null && key == lastChunkByPos.chunkKey) {
                        return lastChunkByPos;
                    }
                    return lastChunkByPos = super.get(key);
                }

                @Override
                public Chunk remove(long key) {
                    if (lastChunkByPos != null && key == lastChunkByPos.chunkKey) {
                        lastChunkByPos = null;
                    }
                    return super.remove(key);
                }
            }; // CraftBukkit
            // Paper end
        """);
        source.insert("before ChunkProviderServer/getLoadedChunkAt(int, int)", """
            // Paper start
            public boolean isChunkGenerated(int x, int z) {
                return this.chunks.containsKey(ChunkCoordIntPair.asLong(x, z)) || this.chunkLoader.chunkExists(x, z);
            }
            // Paper end

        """);
        source.replace("after ChunkProviderServer/getOrLoadChunkAt(int, int)/equal_to", "after ChunkProviderServer/getOrLoadChunkAt(int, int)/call loadNearby", """
                    // CraftBukkit start
                    ChunkRegionLoader loader = null;

                    if (this.chunkLoader instanceof ChunkRegionLoader) {
                        loader = (ChunkRegionLoader) this.chunkLoader;
                    }
                    if (loader != null && loader.chunkExists(i, j)) {
                        chunk = ChunkIOExecutor.syncChunkLoad(world, loader, this, i, j);
        """);
        source.replace("before ChunkProviderServer/getChunkAt(int, int)", "after ChunkProviderServer/getChunkAt(int, int)/chunk", """
            @Nullable
            public Chunk originalGetOrLoadChunkAt(int i, int j) {
                // CraftBukkit end
                Chunk chunk = this.getLoadedChunkAt(i, j);
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int)/k", """
                    chunk = this.loadChunk(i, j);
                    if (chunk != null) {
                        this.chunks.put(ChunkCoordIntPair.a(i, j), chunk);
                        chunk.addEntities();
                        chunk.loadNearby(this, this.chunkGenerator, false); // CraftBukkit
                    }
                }

                return chunk;
            }

            // CraftBukkit start
            public Chunk getChunkIfLoaded(int x, int z) {
                return chunks.get(ChunkCoordIntPair.a(x, z));
            }
            // CraftBukkit end

            public Chunk getChunkAt(int i, int j) {
                return getChunkAt(i, j, null);
            }

            public Chunk getChunkAt(int i, int j, Runnable runnable) {
                return getChunkAt(i, j, runnable, true);
            }

            public Chunk getChunkAt(int i, int j, Runnable runnable, boolean generate) {
                Chunk chunk = world.paperConfig.allowPermaChunkLoaders ? getLoadedChunkAt(i, j) : getChunkIfLoaded(i, j); // Paper - Configurable perma chunk loaders
                ChunkRegionLoader loader = null;

                if (this.chunkLoader instanceof ChunkRegionLoader) {
                    loader = (ChunkRegionLoader) this.chunkLoader;

                }
                // We can only use the queue for already generated chunks
                if (chunk == null && loader != null && loader.chunkExists(i, j)) {
                    if (runnable != null) {
                        ChunkIOExecutor.queueChunkLoad(world, loader, this, i, j, runnable);
                        return null;
                    } else {
                        chunk = ChunkIOExecutor.syncChunkLoad(world, loader, this, i, j);

                        // Paper start - If there was an issue loading the chunk from region, stage1 will fail and stage2 will load it sync
                        // all we need to do is fetch an instance
                        if (chunk == null) {
                            chunk = getChunkIfLoaded(i, j);
                        }
                        // Paper end
                    }
                } else if (chunk == null && generate) {
                    chunk = originalGetChunkAt(i, j);
                }

                // If we didn't load the chunk async and have a callback run it now
                if (runnable != null) {
                    runnable.run();
                }

                return chunk;
            }

            public Chunk originalGetChunkAt(int i, int j) {
                Chunk chunk = this.originalGetOrLoadChunkAt(i, j);
                // CraftBukkit end

                if (chunk == null) {
                    world.timings.syncChunkLoadTimer.startTiming(); // Spigot
        """);
        source.replace("after ChunkProviderServer/getChunkAt(int, int)/call addEntities", "after ChunkProviderServer/getChunkAt(int, int)/call loadNearby", """
                    chunk.loadNearby(this, this.chunkGenerator, true); // CraftBukkit
                    world.timings.syncChunkLoadTimer.stopTiming(); // Spigot
        """);
        source.replace("after ChunkProviderServer/loadChunk(int, int)/exception", "after ChunkProviderServer/loadChunk(int, int)/call error", """
                    // Paper start
                    String msg = "Couldn\\'t load chunk";
                    ChunkProviderServer.a.error(msg, exception);
                    ServerInternalException.reportInternalException(exception);
                    // Paper end
        """);
        source.replace("ChunkProviderServer/saveChunkNOP(Chunk)/call b", """
                    // this.chunkLoader.b(this.world, chunk); // Spigot
        """);
        source.replace("after ChunkProviderServer/saveChunkNOP(Chunk)/exception", "after ChunkProviderServer/saveChunkNOP(Chunk)/call error", """
                    // Paper start
                    String msg = "Couldn\\'t save entities";
                    ChunkProviderServer.a.error(msg, exception);
                    ServerInternalException.reportInternalException(exception);
                    // Paper end
        """);
        source.replace("before ChunkProviderServer/saveChunk(Chunk)", "before ChunkProviderServer/saveChunk(Chunk)/call getTime", """
            public void saveChunk(Chunk chunk, boolean unloaded) { // Spigot
                try (co.aikar.timings.Timing timed = world.timings.chunkSaveData.startTiming()) {
        """);
        source.replace("after ChunkProviderServer/saveChunk(Chunk)/call getTime", "before ChunkProviderServer/saveChunk(Chunk)/ioexception", """
                    this.chunkLoader.saveChunk(this.world, chunk, unloaded); // Spigot
        """);
        source.replace("after ChunkProviderServer/saveChunk(Chunk)/ioexception", "before ChunkProviderServer/saveChunk(Chunk)/exceptionworldconflict", """
                    // Paper start
                    String msg = "Couldn\\'t save chunk";
                    ChunkProviderServer.a.error(msg, ioexception);
                    ServerInternalException.reportInternalException(ioexception);
        """);
        source.replace("after ChunkProviderServer/saveChunk(Chunk)/exceptionworldconflict", "after ChunkProviderServer/saveChunk(Chunk)/use exceptionworldconflict", """
                    String msg = "Couldn\\'t save chunk; already in use by another instance of Minecraft?";
                    ChunkProviderServer.a.error(msg, exceptionworldconflict);
                    ServerInternalException.reportInternalException(exceptionworldconflict);
        """);
        source.replace("after ChunkProviderServer/a(boolean)/i", "after ChunkProviderServer/a(boolean)/arraylist", "");
        source.replace("before ChunkProviderServer/a(boolean)/j", "after ChunkProviderServer/a(boolean)/chunk", """
                // CraftBukkit start
                // Paper start
                final ChunkRegionLoader chunkLoader = (ChunkRegionLoader) world.getChunkProviderServer().chunkLoader;
                final int queueSize = chunkLoader.getQueueSize();

                final long now = System.currentTimeMillis();
                final long timeSince = (now - lastSaveStatPrinted) / 1000;
                final Integer printRateSecs = Integer.getInteger("printSaveStats");
                if (printRateSecs != null && timeSince >= printRateSecs) {
                    final String timeStr = "/" + timeSince  +"s";
                    final long queuedSaves = chunkLoader.getQueuedSaves();
                    long queuedDiff = queuedSaves - lastQueuedSaves;
                    lastQueuedSaves = queuedSaves;

                    final long processedSaves = chunkLoader.getProcessedSaves();
                    long processedDiff = processedSaves - lastProcessedSaves;
                    lastProcessedSaves = processedSaves;

                    lastSaveStatPrinted = now;
                    if (processedDiff > 0 || queueSize > 0 || queuedDiff > 0) {
                        System.out.println("[Chunk Save Stats] " + world.worldData.getName() +
                            " - Current: " + queueSize +
                            " - Queued: " + queuedDiff + timeStr +
                            " - Processed: " +processedDiff + timeStr
                        );
                    }
                }

                if (queueSize > world.paperConfig.queueSizeAutoSaveThreshold){
                    return false;
                }
                final int autoSaveLimit = world.paperConfig.maxAutoSaveChunksPerTick;
                // Paper end
                Iterator iterator = this.chunks.values().iterator();
                while (iterator.hasNext()) {
                    Chunk chunk = (Chunk) iterator.next();
                    // CraftBukkit end
        """);
        source.replace("after ChunkProviderServer/a(boolean)/call a", "before ChunkProviderServer/a(boolean)/call f", """
                        this.saveChunk(chunk, false); // Spigot
        """);
        source.replace("ChunkProviderServer/a(boolean)/equal_to", """
                        if (!flag && i >= autoSaveLimit) { // Spigot - // Paper - Incremental Auto Save - cap max per tick
        """);
        source.insert("before ChunkProviderServer/unloadChunks()", """
            private static final double UNLOAD_QUEUE_RESIZE_FACTOR = 0.96;

        """);
        source.insert("before ChunkProviderServer/unloadChunks()/iterator", """
                        // Spigot start
                        org.spigotmc.SlackActivityAccountant activityAccountant = this.world.getMinecraftServer().slackActivityAccountant;
                        activityAccountant.startActivity(0.5);
                        int targetSize = Math.min(this.unloadQueue.size() - 100,  (int) (this.unloadQueue.size() * UNLOAD_QUEUE_RESIZE_FACTOR)); // Paper - Make more aggressive
                        // Spigot end

        """);
        source.replace("ChunkProviderServer/unloadChunks()/i", """
                        while (iterator.hasNext()) { // Spigot
        """);
        source.insert("after ChunkProviderServer/unloadChunks()/olong", """
                            iterator.remove(); // Spigot
        """);
        source.replace("after ChunkProviderServer/unloadChunks()/not_equal_to", "after ChunkProviderServer/unloadChunks()/prefix_increment", """
                                // CraftBukkit start - move unload logic to own method
                                chunk.setShouldUnload(false); // Paper
                                if (!unloadChunk(chunk, true)) {
                                    continue;
                                }
                                // CraftBukkit end

                                // Spigot start
                                if (this.unloadQueue.size() <= targetSize && activityAccountant.activityTimeIsExhausted()) {
                                    break;
                                }
                                // Spigot end
                            }
                        }

                        activityAccountant.endActivity(); // Spigot
                    }
                    // Paper start - delayed chunk unloads
                    long now = System.currentTimeMillis();
                    long unloadAfter = world.paperConfig.delayChunkUnloadsBy;
                    if (unloadAfter > 0) {
                        //noinspection Convert2streamapi
                        for (Chunk chunk : chunks.values()) {
                            if (chunk.scheduledForUnload != null && now - chunk.scheduledForUnload > unloadAfter) {
                                chunk.scheduledForUnload = null;
                                unload(chunk);
        """);
        source.insert("after ChunkProviderServer/unloadChunks()/if [2/3]", """
                    // Paper end
        """);
        source.insert("after ChunkProviderServer/unloadChunks()", """

            // CraftBukkit start
            public boolean unloadChunk(Chunk chunk, boolean save) {
                ChunkUnloadEvent event = new ChunkUnloadEvent(chunk.bukkitChunk, save);
                this.world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return false;
                }
                save = event.isSaveChunk();
                chunk.lightingQueue.processUnload(); // Paper

                // Update neighbor counts
                for (int x = -2; x < 3; x++) {
                    for (int z = -2; z < 3; z++) {
                        if (x == 0 && z == 0) {
                            continue;
                        }

                        Chunk neighbor = this.getChunkIfLoaded(chunk.locX + x, chunk.locZ + z);
                        if (neighbor != null) {
                            neighbor.setNeighborUnloaded(-x, -z);
                            chunk.setNeighborUnloaded(x, z);
                        }
                    }
                }
                // Moved from unloadChunks above
                chunk.removeEntities();
                if (save) {
                    this.saveChunk(chunk, true); // Spigot
                    this.saveChunkNOP(chunk);
                }
                this.chunks.remove(chunk.chunkKey);
                return true;
            }
            // CraftBukkit end
        """);
    }
}
