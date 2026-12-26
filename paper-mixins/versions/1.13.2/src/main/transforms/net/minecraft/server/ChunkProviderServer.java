package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProviderServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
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
            public final Long2ObjectMap<Chunk> chunks = new ChunkMap(8192); // Paper - remove synchronize - we keep everything on main for manip
        """);
        source.replace("after ChunkProviderServer/chunkScheduler", "before ChunkProviderServer/world", """
            final SchedulerBatch<ChunkCoordIntPair, ChunkStatus, ProtoChunk> batchScheduler; // Paper
        """);
        source.replace("after ChunkProviderServer/world", "after ChunkProviderServer/asyncTaskHandler", """
            final IAsyncTaskHandler asyncTaskHandler; // Paper
        """);
        source.replace("ChunkProviderServer/<init>(WorldServer, IChunkLoader, ChunkGenerator<?>, IAsyncTaskHandler)/int_literal", """
                this.chunkScheduler = new ChunkTaskScheduler(0, worldserver, chunkgenerator, ichunkloader, iasynctaskhandler); // CraftBukkit - very buggy, broken in lots of __subtle__ ways. Same goes for async chunk loading. Also Bukkit API / plugins can't handle async events at all anyway.
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int, boolean, boolean)", """
            // Paper start - defaults if Async Chunks is not enabled
            boolean chunkGoingToExists(int x, int z) {
                final long k = ChunkCoordIntPair.asLong(x, z);
                return chunkScheduler.progressCache.containsKey(k);
            }
            public void bumpPriority(ChunkCoordIntPair coords) {
                // do nothing, override in async
            }

            public List<ChunkCoordIntPair> getSpiralOutChunks(BlockPosition blockposition, int radius) {
                List<ChunkCoordIntPair> list = com.google.common.collect.Lists.newArrayList();

                list.add(new ChunkCoordIntPair(blockposition.getX() >> 4, blockposition.getZ() >> 4));
                for (int r = 1; r <= radius; r++) {
                    int x = -r;
                    int z = r;

                    // Iterates the edge of half of the box; then negates for other half.
                    while (x <= r && z > -r) {
                        list.add(new ChunkCoordIntPair((blockposition.getX() + (x << 4)) >> 4, (blockposition.getZ() + (z << 4)) >> 4));
                        list.add(new ChunkCoordIntPair((blockposition.getX() - (x << 4)) >> 4, (blockposition.getZ() - (z << 4)) >> 4));

                        if (x < r) {
                            x++;
                        } else {
                            z--;
                        }
                    }
                }
                return list;
            }

            public Chunk getChunkAt(int x, int z, boolean load, boolean gen, Consumer<Chunk> consumer) {
                return getChunkAt(x, z, load, gen, false, consumer);
            }
            public Chunk getChunkAt(int x, int z, boolean load, boolean gen, boolean priority, Consumer<Chunk> consumer) {
                Chunk chunk = getChunkAt(x, z, load, gen);
                if (consumer != null) {
                    consumer.accept(chunk);
                }
                return chunk;
            }

            PaperAsyncChunkProvider.CancellableChunkRequest requestChunk(int x, int z, boolean gen, boolean priority, Consumer<Chunk> consumer) {
                Chunk chunk = getChunkAt(x, z, gen, priority, consumer);
                return new PaperAsyncChunkProvider.CancellableChunkRequest() {
                    @Override
                    public void cancel() {

                    }

                    @Override
                    public Chunk getChunk() {
                        return chunk;
                    }
                };
            }
            // Paper end

        """);
        source.insert("after ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/chunk", """
                // Paper start - do already loaded checks before synchronize
                long k = ChunkCoordIntPair.a(i, j);
                chunk = (Chunk) this.chunks.get(k);
                if (chunk != null) {
                    //this.lastChunk = chunk; // Paper remove vanilla lastChunk
                    return chunk;
                }
                // Paper end
        """);
        source.replace("ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/equal_to", """
                    // Paper start - remove vanilla lastChunk, we do it more accurately
                    /* if (this.lastChunk != null && this.lastChunk.locX == i && this.lastChunk.locZ == j) {
        """);
        source.replace("tail ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/block [3/13]", "after ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/if [1/4]", """
                    }*/ // Paper end
        """);
        source.replace("ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/k", """
                    // Paper start - move up
                    //long k = ChunkCoordIntPair.a(i, j);
        """);
        source.replace("ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/call get", """
                    /*chunk = (Chunk) this.chunks.get(k);
        """);
        source.replace("head ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/block [4/13]", "before ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/return [2/5]", """
                        //this.lastChunk = chunk; // Paper remove vanilla lastChunk
        """);
        source.replace("tail ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/block [4/13]", "after ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/if [2/4]", """
                    }*/
                    // Paper end
        """);
        source.replace("after ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/use flag", "before ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/chunk1", """
                        try (co.aikar.timings.Timing timing = world.timings.syncChunkLoadTimer.startTiming()) { // Paper
        """);
        source.replace("after ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/use flag1", "before ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/call b", """
                    try (co.aikar.timings.Timing timing = world.timings.chunkGeneration.startTiming()) { // Paper
        """);
        source.insert("after ChunkProviderServer/getChunkAt(int, int, boolean, boolean)/try [2/2]", """
                    // finally { world.timings.syncChunkLoadTimer.stopTiming(); } // Spigot // Paper
        """);
        source.insert("after ChunkProviderServer/getChunkAt(int, int, boolean, boolean)", """

            // CraftBukkit start
            public Chunk generateChunk(int x, int z) {
                try {
                    this.batchScheduler.b();
                    ChunkCoordIntPair pos = new ChunkCoordIntPair(x, z);
                    this.chunkScheduler.forcePolluteCache(pos);
                    ((ChunkRegionLoader) this.chunkLoader).blacklist.add(pos.a());
                    this.batchScheduler.a(pos);
                    CompletableFuture<ProtoChunk> completablefuture = this.batchScheduler.c();

                    Chunk chunk = (Chunk) completablefuture.thenApply(this::a).join();
                    ((ChunkRegionLoader) this.chunkLoader).blacklist.remove(pos.a());
                    return chunk;
                } catch (RuntimeException runtimeexception) {
                    throw this.a(x, z, (Throwable) runtimeexception);
                }
            }
            // CraftBukkit end
        """);
        source.replace("before ChunkProviderServer/a(Iterable<ChunkCoordIntPair>, Consumer<Chunk>)", "head ChunkProviderServer/a(Iterable<ChunkCoordIntPair>, Consumer<Chunk>)", """
            public CompletableFuture<Void> loadAllChunks(Iterable<ChunkCoordIntPair> iterable, Consumer<Chunk> consumer) { return a(iterable, consumer).thenCompose(protoChunk -> null); } // Paper - overriden in async chunk provider
            private CompletableFuture<ProtoChunk> a(Iterable<ChunkCoordIntPair> iterable, Consumer<Chunk> consumer) { // Paper - mark private, use above method
        """);
        source.insert("before ChunkProviderServer/a(int, int, Throwable)", """
            ReportedException generateChunkError(int i, int j, Throwable throwable) { return a(i, j, throwable); } // Paper - OBFHELPER
        """);
        source.replace("after ChunkProviderServer/a(IChunkAccess)/call put", "after ChunkProviderServer/a(IChunkAccess)/access lastChunk", """
                    //this.lastChunk = chunk; // Paper
        """);
        source.replace("before ChunkProviderServer/saveChunk(IChunkAccess)", "before ChunkProviderServer/saveChunk(IChunkAccess)/call getTime", """
            public void saveChunk(IChunkAccess ichunkaccess, boolean unloaded) { // Spigot
                try (co.aikar.timings.Timing timed = world.timings.chunkSaveData.startTiming()) { // Paper - Timings
        """);
        source.replace("after ChunkProviderServer/saveChunk(IChunkAccess)/call getTime", "before ChunkProviderServer/saveChunk(IChunkAccess)/ioexception", """
                    this.chunkLoader.saveChunk(this.world, ichunkaccess, unloaded); // Spigot
        """);
        source.replace("after ChunkProviderServer/saveChunk(IChunkAccess)/ioexception", "before ChunkProviderServer/saveChunk(IChunkAccess)/exceptionworldconflict", """
                    // Paper start
                    String msg = "Couldn\\'t save chunk";
                    ChunkProviderServer.a.error(msg, ioexception);
                    ServerInternalException.reportInternalException(ioexception);
        """);
        source.replace("after ChunkProviderServer/saveChunk(IChunkAccess)/exceptionworldconflict", "after ChunkProviderServer/saveChunk(IChunkAccess)/use exceptionworldconflict", """
                    ChunkProviderServer.a.error("Couldn\\'t save chunk; already in use by another instance of Minecraft?", exceptionworldconflict);
                    String msg = "Couldn\\'t save chunk; already in use by another instance of Minecraft?";
                    ChunkProviderServer.a.error(msg, exceptionworldconflict);
                    ServerInternalException.reportInternalException(exceptionworldconflict);
                    // Paper end
        """);
        source.insert("before ChunkProviderServer/a(boolean)/while_loop", """
                    // Paper start
                    final ChunkRegionLoader chunkLoader = (ChunkRegionLoader) world.getChunkProvider().chunkLoader;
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
                    if (!flag && queueSize > world.paperConfig.queueSizeAutoSaveThreshold){
                        return false;
                    }
                    // Paper end
        """);
        source.replace("after ChunkProviderServer/a(boolean)/call c", "after ChunkProviderServer/a(boolean)/call saveChunk", """
                            this.saveChunk(chunk, false); // Spigot
        """);
        source.replace("ChunkProviderServer/a(boolean)/equal_to", """
                            if (!flag && i >= world.paperConfig.maxAutoSaveChunksPerTick) { // Spigot - // Paper - Incremental Auto Save - cap max
        """);
        source.replace("head ChunkProviderServer/close()", "before ChunkProviderServer/close()/call a", """
                // Paper start - we do not need to wait for chunk generations to finish on close
                /*try {
        """);
        source.replace("after ChunkProviderServer/close()/call error", "after ChunkProviderServer/close()/try", """
                }*/
                // Paper end
        """);
        source.insert("before ChunkProviderServer/unloadChunks(BooleanSupplier)", """
            private static final double UNLOAD_QUEUE_RESIZE_FACTOR = 0.96; // Spigot

        """);
        source.insert("before ChunkProviderServer/unloadChunks(BooleanSupplier)/iterator", """
                        // Spigot start
                        org.spigotmc.SlackActivityAccountant activityAccountant = this.world.getMinecraftServer().slackActivityAccountant;
                        activityAccountant.startActivity(0.5);
                        int targetSize = Math.min(this.unloadQueue.size() - 100,  (int) (this.unloadQueue.size() * UNLOAD_QUEUE_RESIZE_FACTOR)); // Paper - Make more aggressive
                        // Spigot end
        """);
        source.replace("ChunkProviderServer/unloadChunks(BooleanSupplier)/i", """
                        while (iterator.hasNext()) { // Spigot
        """);
        source.insert("after ChunkProviderServer/unloadChunks(BooleanSupplier)/olong", """
                            iterator.remove(); // Spigot
        """);
        source.replace("after ChunkProviderServer/unloadChunks(BooleanSupplier)/not_equal_to", "after ChunkProviderServer/unloadChunks(BooleanSupplier)/prefix_increment", """
                                    // CraftBukkit start - move unload logic to own method
                                    if (!unloadChunk(chunk, true)) {
                                        continue;
                                    }
                                    // CraftBukkit end

                                    // Spigot start
                                    if (!booleansupplier.getAsBoolean() && this.unloadQueue.size() <= targetSize && activityAccountant.activityTimeIsExhausted()) {
                                        break;
                                    }
                                    // Spigot end
        """);
        source.insert("after ChunkProviderServer/unloadChunks(BooleanSupplier)/for_loop", """
                        activityAccountant.endActivity(); // Spigot
        """);
        source.insert("after ChunkProviderServer/unloadChunks(BooleanSupplier)/if [2/3]", """
                    // Paper start - delayed chunk unloads
                    long now = System.currentTimeMillis();
                    long unloadAfter = world.paperConfig.delayChunkUnloadsBy;
                    if (unloadAfter > 0) {
                        //noinspection Convert2streamapi
                        for (Chunk chunk : chunks.values()) {
                            if (chunk.scheduledForUnload != null && now - chunk.scheduledForUnload > unloadAfter) {
                                chunk.scheduledForUnload = null;
                                unload(chunk);
                            }
                        }
                    }
                    // Paper end
        """);
        source.insert("after ChunkProviderServer/unloadChunks(BooleanSupplier)", """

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

                        Chunk neighbor = this.chunks.get(ChunkCoordIntPair.asLong(chunk.locX + x, chunk.locZ + z)); // Paper
                        if (neighbor != null) {
                            neighbor.setNeighborUnloaded(-x, -z);
                            chunk.setNeighborUnloaded(x, z);
                        }
                    }
                }
                // Moved from unloadChunks above
                synchronized (this.chunkLoader) {
                    chunk.removeEntities();
                    if (save) {
                        this.saveChunk(chunk, true); // Spigot
                    }
                    this.chunks.remove(chunk.chunkKey);
                    // this.lastChunk = null; // Paper
                }
                return true;
            }
            // CraftBukkit end
        """);
        source.replace("head ChunkProviderServer/isLoaded(int, int)", "tail ChunkProviderServer/isLoaded(int, int)", """
                return this.chunks.get(ChunkCoordIntPair.asLong(i, j)) != null; // Paper - use get for last access
        """);
    }
}
