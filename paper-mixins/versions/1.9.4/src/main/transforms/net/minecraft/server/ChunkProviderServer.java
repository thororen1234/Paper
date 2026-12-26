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
        import org.bukkit.Server;
        import org.bukkit.craftbukkit.chunkio.ChunkIOExecutor;
        import org.bukkit.event.world.ChunkUnloadEvent;
        // CraftBukkit end
        """);
        source.replace("after ChunkProviderServer/a", "after ChunkProviderServer/unloadQueue", """
            public final it.unimi.dsi.fastutil.longs.LongSet unloadQueue = new it.unimi.dsi.fastutil.longs.LongArraySet(); // PAIL: private -> public // Paper
        """);
        source.replace("ChunkProviderServer/chunks", """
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
        source.insert("after ChunkProviderServer/getOrLoadChunkAt(int, int)/equal_to", """
                    // CraftBukkit start
                    ChunkRegionLoader loader = null;

                    if (this.chunkLoader instanceof ChunkRegionLoader) {
                        loader = (ChunkRegionLoader) this.chunkLoader;
                    }
                    if (loader != null && loader.chunkExists(world, i, j)) {
                        chunk = ChunkIOExecutor.syncChunkLoad(world, loader, this, i, j);
                    }
                }

                return chunk;
            }

            @Nullable
            public Chunk originalGetOrLoadChunkAt(int i, int j) {
                // CraftBukkit end
                Chunk chunk = this.getLoadedChunkAt(i, j);

                if (chunk == null) {
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int)", """
            // CraftBukkit start
            public Chunk getChunkIfLoaded(int x, int z) {
                return chunks.get(ChunkCoordIntPair.a(x, z));
            }
            // CraftBukkit end

        """);
        source.replace("head ChunkProviderServer/getChunkAt(int, int)", "after ChunkProviderServer/getChunkAt(int, int)/chunk", """
                return getChunkAt(i, j, null);
            }

            public Chunk getChunkAt(int i, int j, Runnable runnable) {
                return getChunkAt(i, j, runnable, true);
            }

            public Chunk getChunkAt(int i, int j, Runnable runnable, boolean generate) {
                Chunk chunk = getChunkIfLoaded(i, j);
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
                boolean newChunk = false;
                // CraftBukkit end
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int)/k", """
                    world.timings.syncChunkLoadTimer.startTiming(); // Spigot
        """);
        source.insert("after ChunkProviderServer/getChunkAt(int, int)/try", """
                    newChunk = true; // CraftBukkit
        """);
        source.insert("after ChunkProviderServer/getChunkAt(int, int)/call addEntities", """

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

                            Chunk neighbor = MCUtil.getLoadedChunkWithoutMarkingActive(this, chunk.locX + x, chunk.locZ + z); // Paper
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
        source.replace("after ChunkProviderServer/loadChunk(int, int)/exception", "after ChunkProviderServer/loadChunk(int, int)/call error", """
                    // Paper start
                    String msg = "Couldn\\'t load chunk";
                    ChunkProviderServer.a.error(msg, exception);
                    ServerInternalException.reportInternalException(exception);
                    // Paper end
        """);
        source.replace("after ChunkProviderServer/saveChunkNOP(Chunk)/exception", "after ChunkProviderServer/saveChunkNOP(Chunk)/call error", """
                    // Paper start
                    String msg = "Couldn\\'t save entities";
                    ChunkProviderServer.a.error(msg, exception);
                    ServerInternalException.reportInternalException(exception);
                    // Paper end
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
                Iterator iterator = this.chunks.values().iterator();
                while (iterator.hasNext()) {
                    Chunk chunk = (Chunk) iterator.next();
                    // CraftBukkit end
        """);
        source.replace("ChunkProviderServer/a(boolean)/equal_to", """
                        if (i == 24 && !flag && false) { // Spigot
        """);
        source.insert("after ChunkProviderServer/unloadChunks()/not_equal_to", """
                                chunk.setShouldUnload(false); // Paper
                                // CraftBukkit start
                                ChunkUnloadEvent event = new ChunkUnloadEvent(chunk.bukkitChunk);
                                this.world.getServer().getPluginManager().callEvent(event);
                                if (event.isCancelled()) {
                                    continue;
                                }
                                chunk.lightingQueue.processUnload(); // Paper

                                // Update neighbor counts
                                for (int x = -2; x < 3; x++) {
                                    for (int z = -2; z < 3; z++) {
                                        if (x == 0 && z == 0) {
                                            continue;
                                        }

                                        Chunk neighbor = MCUtil.getLoadedChunkWithoutMarkingActive(this, chunk.locX + x, chunk.locZ + z); // Paper
                                        if (neighbor != null) {
                                            neighbor.setNeighborUnloaded(-x, -z);
                                            chunk.setNeighborUnloaded(x, z);
                                        }
                                    }
                                }
                                // CraftBukkit end

        """);
    }
}
