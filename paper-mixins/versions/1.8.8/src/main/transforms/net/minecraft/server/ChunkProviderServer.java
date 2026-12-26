package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProviderServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ChunkProviderServer", """
        // CraftBukkit start
        import java.util.Random;
        import java.util.logging.Level;

        import org.bukkit.Bukkit;
        import org.bukkit.Server;
        import org.bukkit.craftbukkit.chunkio.ChunkIOExecutor;
        import org.bukkit.craftbukkit.util.LongHash;
        import org.bukkit.craftbukkit.util.LongHashSet;
        import org.bukkit.craftbukkit.util.LongObjectHashMap;
        import org.bukkit.event.world.ChunkUnloadEvent;
        import org.github.paperspigot.event.ServerExceptionEvent;
        import org.github.paperspigot.exception.ServerInternalException;
        // CraftBukkit end

        """);
        source.replace("after ChunkProviderServer/b", "after ChunkProviderServer/unloadQueue", """
            public LongHashSet unloadQueue = new LongHashSet(); // CraftBukkit - LongHashSet
        """);
        source.replace("after ChunkProviderServer/chunkLoader", "before ChunkProviderServer/world", """
            public boolean forceChunkLoad = false; // CraftBukkit - true -> false
            public LongObjectHashMap<Chunk> chunks = new LongObjectHashMap<Chunk>();
        """);
        source.replace("head ChunkProviderServer/isChunkLoaded(int, int)", "tail ChunkProviderServer/isChunkLoaded(int, int)", """
                return this.chunks.containsKey(LongHash.toLong(i, j)); // CraftBukkit
        """);
        source.replace("before ChunkProviderServer/a()", "tail ChunkProviderServer/a()", """
            // CraftBukkit start - Change return type to Collection and return the values of our chunk map
            public java.util.Collection a() {
                // return this.chunkList;
                return this.chunks.values();
                // CraftBukkit end
        """);
        source.insert("head ChunkProviderServer/queueUnload(int, int)", """
                // PaperSpigot start - Asynchronous lighting updates
                Chunk chunk = chunks.get(LongHash.toLong(i, j));
                if (chunk != null && chunk.world.paperSpigotConfig.useAsyncLighting && (chunk.pendingLightUpdates.get() > 0 || chunk.world.getTime() - chunk.lightUpdateTime < 20)) {
                    return;
                }
                // PaperSpigot end
                // PaperSpigot start - Don't unload chunk if it contains an entity that loads chunks
                if (chunk != null) {
                    for (List<Entity> entities : chunk.entitySlices) {
                        for (Entity entity : entities) {
                            if (entity.loadChunks) {
                                return;
                            }
                        }
                    }
                }
                // PaperSpigot end
        """);
        source.replace("after ChunkProviderServer/queueUnload(int, int)/call c", "tail ChunkProviderServer/queueUnload(int, int)/block [3/4]", """
                        // CraftBukkit start
                        this.unloadQueue.add(i, j);

                        Chunk c = chunks.get(LongHash.toLong(i, j));
                        if (c != null) {
                            c.mustSave = true;
                        }
                        // CraftBukkit end
        """);
        source.replace("head ChunkProviderServer/queueUnload(int, int)/block [4/4]", "tail ChunkProviderServer/queueUnload(int, int)/block [4/4]", """
                    // CraftBukkit start
                    this.unloadQueue.add(i, j);

                    Chunk c = chunks.get(LongHash.toLong(i, j));
                    if (c != null) {
                        c.mustSave = true;
                    }
                    // CraftBukkit end
        """);
        source.replace("head ChunkProviderServer/b()", "after ChunkProviderServer/b()/iterator", """
                Iterator iterator = this.chunks.values().iterator();
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int)", """
            // CraftBukkit start - Add async variant, provide compatibility
            public Chunk getChunkIfLoaded(int x, int z) {
                return chunks.get(LongHash.toLong(x, z));
            }

        """);
        source.replace("head ChunkProviderServer/getChunkAt(int, int)", "after ChunkProviderServer/getChunkAt(int, int)/k", """
                return getChunkAt(i, j, null);
            }
        """);
        source.replace("before ChunkProviderServer/getChunkAt(int, int)/call remove", "after ChunkProviderServer/getChunkAt(int, int)/chunk", """
            public Chunk getChunkAt(int i, int j, Runnable runnable) {
                unloadQueue.remove(i, j);
                Chunk chunk = chunks.get(LongHash.toLong(i, j));
                ChunkRegionLoader loader = null;

                if (this.chunkLoader instanceof ChunkRegionLoader) {
                    loader = (ChunkRegionLoader) this.chunkLoader;

                }
                // We can only use the queue for already generated chunks
                if (chunk == null && loader != null && loader.chunkExists(world, i, j)) {
                    if (runnable != null) {
                        ChunkIOExecutor.queueChunkLoad(world, loader, this, i, j, runnable);
                        return null;
                    } else {
                        chunk = ChunkIOExecutor.syncChunkLoad(world, loader, this, i, j);
                    }
                } else if (chunk == null) {
                    chunk = originalGetChunkAt(i, j);
                }

                // If we didn't load the chunk async and have a callback run it now
                if (runnable != null) {
                    runnable.run();
                }

                return chunk;
            }
            public Chunk originalGetChunkAt(int i, int j) {
                this.unloadQueue.remove(i, j);
                Chunk chunk = (Chunk) this.chunks.get(LongHash.toLong(i, j));
                boolean newChunk = false;
                // CraftBukkit end
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int)/call loadChunk", """
                    world.timings.syncChunkLoadTimer.startTiming(); // Spigot
        """);
        source.replace("after ChunkProviderServer/getChunkAt(int, int)/new_array", "before ChunkProviderServer/getChunkAt(int, int)/call getName", """
                                crashreportsystemdetails.a("Position hash", (Object) Long.valueOf(LongHash.toLong(i, j))); // CraftBukkit - Use LongHash
        """);
        source.insert("after ChunkProviderServer/getChunkAt(int, int)/if [3/3]", """
                        newChunk = true; // CraftBukkit
        """);
        source.replace("before ChunkProviderServer/getChunkAt(int, int)/call put", "after ChunkProviderServer/getChunkAt(int, int)/call add", """
                    this.chunks.put(LongHash.toLong(i, j), chunk);
        \s\s\s\s\s\s\s\s\s\s\s\s
        """);
        source.insert("after ChunkProviderServer/getChunkAt(int, int)/call addEntities", """
        \s\s\s\s\s\s\s\s\s\s\s\s
                    // CraftBukkit start
                    Server server = world.getServer();
                    if (server != null) {
                        /*
                         * If it's a new world, the first few chunks are generated inside
                         * the World constructor. We can't reliably alter that, so we have
                         * no way of creating a CraftWorld/CraftServer at that point.
                         */
                        server.getPluginManager().callEvent(new org.bukkit.event.world.ChunkLoadEvent(chunk.bukkitChunk, newChunk));
                    }

                    // Update neighbor counts
                    for (int x = -2; x < 3; x++) {
                        for (int z = -2; z < 3; z++) {
                            if (x == 0 && z == 0) {
                                continue;
                            }

                            Chunk neighbor = this.getChunkIfLoaded(chunk.locX + x, chunk.locZ + z);
                            if (neighbor != null) {
                                neighbor.setNeighborLoaded(-x, -z);
                                chunk.setNeighborLoaded(x, z);
                            }
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("after ChunkProviderServer/getChunkAt(int, int)/call loadNearby", """
                    world.timings.syncChunkLoadTimer.stopTiming(); // Spigot
        """);
        source.replace("head ChunkProviderServer/getOrCreateChunk(int, int)", "after ChunkProviderServer/getOrCreateChunk(int, int)/chunk", """
                // CraftBukkit start
                Chunk chunk = (Chunk) this.chunks.get(LongHash.toLong(i, j));
        """);
        source.replace("before ChunkProviderServer/getOrCreateChunk(int, int)/return", "tail ChunkProviderServer/getOrCreateChunk(int, int)", """
                chunk = chunk == null ? (!this.world.ad() && !this.forceChunkLoad ? this.emptyChunk : this.getChunkAt(i, j)) : chunk;

                if (chunk == emptyChunk) return chunk;
                if (i != chunk.locX || j != chunk.locZ) {
                    // Paper start
                    String msg = "Chunk (" + chunk.locX + ", " + chunk.locZ + ") stored at  (" + i + ", " + j + ") in world '" + world.getWorld().getName() + "'";
                    b.error(msg);
                    b.error(chunk.getClass().getName());
                    ServerInternalException ex = new ServerInternalException(msg);
                    ex.printStackTrace();
                    Bukkit.getPluginManager().callEvent(new ServerExceptionEvent(ex));
                    // Paper end
                }

                return chunk;
                // CraftBukkit end
        """);
        source.insert("before ChunkProviderServer/loadChunk(int, int)/call recreateStructures", """
                                world.timings.syncChunkLoadStructuresTimer.startTiming(); // Spigot
        """);
        source.insert("after ChunkProviderServer/loadChunk(int, int)/call recreateStructures", """
                                world.timings.syncChunkLoadStructuresTimer.stopTiming(); // Spigot
        """);
        source.replace("after ChunkProviderServer/loadChunk(int, int)/exception", "after ChunkProviderServer/loadChunk(int, int)/call error", """
                        // Paper start
                        String msg = "Couldn\\'t load chunk";
                        ChunkProviderServer.b.error(msg, exception);
                        ServerInternalException.reportInternalException(exception);
                        // Paper end
        """);
        source.insert("before ChunkProviderServer/getChunkAt(IChunkProvider, int, int)/call e", """

                        // CraftBukkit start
                        BlockSand.instaFall = true;
                        Random random = new Random();
                        random.setSeed(world.getSeed());
                        long xRand = random.nextLong() / 2L * 2L + 1L;
                        long zRand = random.nextLong() / 2L * 2L + 1L;
                        random.setSeed((long) i * xRand + (long) j * zRand ^ world.getSeed());

                        org.bukkit.World world = this.world.getWorld();
                        if (world != null) {
                            this.world.populating = true;
                            try {
                                for (org.bukkit.generator.BlockPopulator populator : world.getPopulators()) {
                                    populator.populate(world, random, chunk.bukkitChunk);
                                }
                            } finally {
                                this.world.populating = false;
                            }
                        }
                        BlockSand.instaFall = false;
                        this.world.getServer().getPluginManager().callEvent(new org.bukkit.event.world.ChunkPopulateEvent(chunk.bukkitChunk));
                        // CraftBukkit end
        \s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s
        """);
        source.replace("after ChunkProviderServer/saveChunks(boolean, IProgressUpdate)/i", "after ChunkProviderServer/saveChunks(boolean, IProgressUpdate)/arraylist", "");
        source.replace("before ChunkProviderServer/saveChunks(boolean, IProgressUpdate)/j", "after ChunkProviderServer/saveChunks(boolean, IProgressUpdate)/chunk", """
                // CraftBukkit start
                Iterator iterator = this.chunks.values().iterator();
                while (iterator.hasNext()) {
                    Chunk chunk = (Chunk) iterator.next();
                    // CraftBukkit end
        """);
        source.replace("ChunkProviderServer/saveChunks(boolean, IProgressUpdate)/equal_to", """
                        if (i == 24 && !flag && false) { // Spigot
        """);
        source.replace("before ChunkProviderServer/unloadChunks()/i", "after ChunkProviderServer/unloadChunks()/chunk", """
                    // CraftBukkit start
                    Server server = this.world.getServer();
                    for (int i = 0; i < 100 && !this.unloadQueue.isEmpty(); ++i) {
                        long chunkcoordinates = this.unloadQueue.popFirst();
                        Chunk chunk = this.chunks.get(chunkcoordinates);
                        if (chunk == null) continue;

                        ChunkUnloadEvent event = new ChunkUnloadEvent(chunk.bukkitChunk);
                        server.getPluginManager().callEvent(event);
                        if (!event.isCancelled()) {
        """);
        source.replace("after ChunkProviderServer/unloadChunks()/call saveChunkNOP", "after ChunkProviderServer/unloadChunks()/access chunkList", """
                                this.chunks.remove(chunkcoordinates); // CraftBukkit
        """);
        source.replace("before ChunkProviderServer/unloadChunks()/call remove [3/3]", "tail ChunkProviderServer/unloadChunks()/block [4/6]", """
                            // this.unloadQueue.remove(olong);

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
        """);
        source.insert("after ChunkProviderServer/unloadChunks()/for_loop", """
                    // CraftBukkit end
        """);
        source.replace("head ChunkProviderServer/getName()", "tail ChunkProviderServer/getName()", """
                // CraftBukkit - this.chunks.count() -> .size()
                return "ServerChunkCache: " + this.chunks.size() + " Drop: " + this.unloadQueue.size();
        """);
        source.replace("head ChunkProviderServer/getLoadedChunks()", "tail ChunkProviderServer/getLoadedChunks()", """
                // CraftBukkit - this.chunks.count() -> this.chunks.size()
                return this.chunks.size();
        """);
    }
}
