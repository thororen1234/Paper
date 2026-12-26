package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChunkMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access AbstractIterator", """
        import co.aikar.timings.Timing;
        """);
        source.insert("before PlayerChunkMap", """
        // CraftBukkit start
        import java.util.LinkedList;
        // CraftBukkit end

        """);
        source.replace("after PlayerChunkMap/parenthesized", "after PlayerChunkMap/b", """
            }; static final Predicate<EntityPlayer> CAN_GEN_CHUNKS = b; // Paper - OBFHELPER
        """);
        source.replace("PlayerChunkMap/e", """
            private final Long2ObjectMap<PlayerChunk> e = new Long2ObjectOpenHashMap(4096); Long2ObjectMap<PlayerChunk> getChunks() { return e; } // Paper - OBFHELPER
        """);
        source.replace("after PlayerChunkMap/i", "after PlayerChunkMap/j", """
            private int j;public int getViewDistance() { return j; } // Paper OBFHELPER
        """);
        source.insert("after PlayerChunkMap/m", """
            private boolean wasNotEmpty; // CraftBukkit - add field
        """);
        source.replace("before PlayerChunkMap/<init>(WorldServer)/call a", "tail PlayerChunkMap/<init>(WorldServer)", """
                this.a(worldserver.spigotConfig.viewDistance); // Spigot
        """);
        source.insert("after PlayerChunkMap/flush()/minus", """
                    try (Timing ignored = world.timings.doChunkMapUpdate.startTiming()) { // Paper
        """);
        source.insert("after PlayerChunkMap/flush()/for_loop", """
                    } // Paper timing
        """);
        source.insert("before PlayerChunkMap/flush()/iterator", """
                    try (Timing ignored = world.timings.doChunkMapToUpdate.startTiming()) { // Paper
        """);
        source.insert("after PlayerChunkMap/flush()/call clear", """
                    } // Paper timing
        """);
        source.insert("before PlayerChunkMap/flush()/block [7/21]", """
                    try (Timing ignored = world.timings.doChunkMapSortMissing.startTiming()) { // Paper
        """);
        source.insert("tail PlayerChunkMap/flush()/block [6/21]", """
                    } // Paper timing
        """);
        source.insert("before PlayerChunkMap/flush()/block [9/21]", """
                    try (Timing ignored = world.timings.doChunkMapSortSendToPlayers.startTiming()) { // Paper
        """);
        source.insert("tail PlayerChunkMap/flush()/block [8/21]", """
                    } // Paper timing
        """);
        source.replace("before PlayerChunkMap/flush()/k", "after PlayerChunkMap/flush()/l", """
                    try (Timing ignored = world.timings.doChunkMapPlayersNeedingChunks.startTiming()) { // Paper
                    // Spigot start
                    org.spigotmc.SlackActivityAccountant activityAccountant = this.world.getMinecraftServer().slackActivityAccountant;
                    activityAccountant.startActivity(0.5);
                    int chunkGensAllowed = world.paperConfig.maxChunkGensPerTick; // Paper
                    // Spigot end

        """);
        source.insert("after PlayerChunkMap/flush()/flag", """
                            // Paper start
                            if (flag && !playerchunk1.chunkExists && chunkGensAllowed-- <= 0) {
                                continue;
                            }
                            // Paper end
        """);
        source.replace("before PlayerChunkMap/flush()/prefix_decrement [1/2]", "after PlayerChunkMap/flush()/conditional_or", """
                                if (activityAccountant.activityTimeIsExhausted()) { // Spigot
        """);
        source.insert("after PlayerChunkMap/flush()/if [7/14]", """
                        // CraftBukkit start - SPIGOT-2891: remove once chunk has been provided
                        } else {
                            iterator1.remove();
        """);
        source.insert("after PlayerChunkMap/flush()/if [6/14]", """
                        // CraftBukkit end
        """);
        source.insert("tail PlayerChunkMap/flush()/block [10/21]", """

                    activityAccountant.endActivity(); // Spigot
                    } // Paper timing
        """);
        source.replace("head PlayerChunkMap/flush()/block [16/21]", "before PlayerChunkMap/flush()/iterator2", """
                    j = world.paperConfig.maxChunkSendsPerTick; // Paper
                    try (Timing ignored = world.timings.doChunkMapPendingSendToPlayers.startTiming()) { // Paper
        """);
        source.insert("tail PlayerChunkMap/flush()/block [16/21]", """
                    } // Paper timing
        """);
        source.insert("before PlayerChunkMap/flush()/worldprovider", """
                    try (Timing ignored = world.timings.doChunkMapUnloadChunks.startTiming()) { // Paper
        """);
        source.replace("PlayerChunkMap/flush()/call canRespawn", """
                    if (!worldprovider.canRespawn() && !this.world.savingDisabled) { // Paper - respect saving disabled setting
        """);
        source.insert("after PlayerChunkMap/flush()/if [14/14]", """
                    } // Paper timing
        """);
        source.insert("before PlayerChunkMap/flagDirty(BlockPosition)", """
            // CraftBukkit start - add method
            public final boolean isChunkInUse(int x, int z) {
                PlayerChunk pi = getChunk(x, z);
                if (pi != null) {
                    return (pi.players.size() > 0);
                }
                return false;
            }
            // CraftBukkit end

        """);
        source.replace("before PlayerChunkMap/addPlayer(EntityPlayer)/k", "after PlayerChunkMap/addPlayer(EntityPlayer)/call a", """

                // CraftBukkit start - Load nearby chunks first
                List<ChunkCoordIntPair> chunkList = new LinkedList<ChunkCoordIntPair>();

                // Paper start - Player view distance API
                int viewDistance = entityplayer.getViewDistance();
                for (int k = i - viewDistance; k <= i + viewDistance; ++k) {
                    for (int l = j - viewDistance; l <= j + viewDistance; ++l) {
                        // Paper end
                        chunkList.add(new ChunkCoordIntPair(k, l));
        """);
        source.insert("after PlayerChunkMap/addPlayer(EntityPlayer)/block [2/3]", """

                Collections.sort(chunkList, new ChunkCoordComparator(entityplayer));
                for (ChunkCoordIntPair pair : chunkList) {
                    this.c(pair.x, pair.z).a(entityplayer);
                }
                // CraftBukkit end
        """);
        source.replace("before PlayerChunkMap/removePlayer(EntityPlayer)/k", "after PlayerChunkMap/removePlayer(EntityPlayer)/l", """
                // Paper start - Player view distance API
                int viewDistance = entityplayer.getViewDistance();
                for (int k = i - viewDistance; k <= i + viewDistance; ++k) {
                    for (int l = j - viewDistance; l <= j + viewDistance; ++l) {
                        // Paper end
        """);
        source.replace("after PlayerChunkMap/movePlayer(EntityPlayer)/l", "after PlayerChunkMap/movePlayer(EntityPlayer)/i1", """
                    int i1 = entityplayer.getViewDistance(); // Paper - Player view distance API

        """);
        source.insert("after PlayerChunkMap/movePlayer(EntityPlayer)/k1", """

                    List<ChunkCoordIntPair> chunksToLoad = new LinkedList<ChunkCoordIntPair>(); // CraftBukkit
        """);
        source.replace("PlayerChunkMap/movePlayer(EntityPlayer)/call c", """
                                    // this.c(l1, i2).a(entityplayer);
                                    chunksToLoad.add(new ChunkCoordIntPair(l1, i2)); // CraftBukkit
        """);
        source.insert("after PlayerChunkMap/movePlayer(EntityPlayer)/if [5/5]", """
                                } else { // Paper start
                                    PlayerChunk playerchunk = this.getChunk(l1 - j1, i2 - k1);
                                    if (playerchunk != null) {
                                        playerchunk.checkHighPriority(entityplayer); // Paper
                                    }
        """);
        source.insert("after PlayerChunkMap/movePlayer(EntityPlayer)/if [4/5]", """
                                // Paper end
        """);
        source.insert("after PlayerChunkMap/movePlayer(EntityPlayer)/call e", """

                        // CraftBukkit start - send nearest chunks first
                        Collections.sort(chunksToLoad, new ChunkCoordComparator(entityplayer));
                        for (ChunkCoordIntPair pair : chunksToLoad) {
                            // Paper start
                            PlayerChunk c = this.c(pair.x, pair.z);
                            c.checkHighPriority(entityplayer);
                            c.a(entityplayer);
                            // Paper end
                        }
                        // CraftBukkit end
        """);
        source.insert("before PlayerChunkMap/a(int)", """
            public final void setViewDistanceForAll(int viewDistance) { this.a(viewDistance); } // Paper - OBFHELPER
            // Paper start - Separate into two methods
        """);
        source.replace("before PlayerChunkMap/a(int)/k", "after PlayerChunkMap/a(int)/if [2/4]", """
                        this.setViewDistance(entityplayer, i, false); // Paper - Split, don't mark sort pending, we'll handle it after
        """);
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

            void shutdown() {
                getChunks().values().forEach(pchunk -> {
                        PaperAsyncChunkProvider.CancellableChunkRequest chunkRequest = pchunk.chunkRequest;
                        if (chunkRequest != null) {
                            chunkRequest.cancel();
                        }
                });
            }
            // Paper end
        """);
        source.insert("head PlayerChunkMap/a(PlayerChunk)", """
                org.spigotmc.AsyncCatcher.catchOp("Async Player Chunk Add"); // Paper
        """);
        source.insert("head PlayerChunkMap/b(PlayerChunk)", """
                org.spigotmc.AsyncCatcher.catchOp("Async Player Chunk Remove"); // Paper
        """);
        source.replace("after PlayerChunkMap/b(PlayerChunk)/not_equal_to", "after PlayerChunkMap/b(PlayerChunk)/call unload", """
                    // Paper start - delay chunk unloads
                    if (world.paperConfig.delayChunkUnloadsBy <= 0) {
                        this.getWorld().getChunkProvider().unload(chunk);
                    } else {
                        chunk.scheduledForUnload = System.currentTimeMillis();
                    }
                    // Paper end
        """);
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
            public void updateViewDistance(EntityPlayer player, int distanceIn) {
                final int oldViewDistance = player.getViewDistance();

                // This represents the view distance that we will set on the player
                // It can exist as a negative value
                int playerViewDistance = MathHelper.clamp(distanceIn, 3, 32);

                // This value is the one we actually use to update the chunk map
                // We don't ever want this to be a negative
                int toSet = playerViewDistance;

                if (distanceIn < 0) {
                    playerViewDistance = -1;
                    toSet = world.getPlayerChunkMap().getViewDistance();
                }

                if (toSet != oldViewDistance) {
                    // Order matters
                    this.setViewDistance(player, toSet);
                    player.setViewDistance(playerViewDistance);

                    //Force update entity trackers
                    this.getWorld().getTracker().updatePlayer(player);
                }
            }
            // Paper end
        """);
    }
}
