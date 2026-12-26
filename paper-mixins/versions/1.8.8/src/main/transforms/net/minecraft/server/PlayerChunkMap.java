package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChunkMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PlayerChunkMap", """
        // CraftBukkit start
        import java.util.Collections;
        import java.util.Queue;
        import java.util.LinkedList;
        import org.bukkit.craftbukkit.chunkio.ChunkIOExecutor;
        import java.util.HashMap;
        // CraftBukkit end

        """);
        source.replace("after PlayerChunkMap/d", "after PlayerChunkMap/f", """
            private final Queue<PlayerChunkMap.PlayerChunk> e = new java.util.concurrent.ConcurrentLinkedQueue<PlayerChunkMap.PlayerChunk>(); // CraftBukkit ArrayList -> ConcurrentLinkedQueue
            private final Queue<PlayerChunkMap.PlayerChunk> f = new java.util.concurrent.ConcurrentLinkedQueue<PlayerChunkMap.PlayerChunk>(); // CraftBukkit ArrayList -> ConcurrentLinkedQueue
        """);
        source.insert("after PlayerChunkMap/i", """
            private boolean wasNotEmpty; // CraftBukkit - add field
        """);
        source.replace("before PlayerChunkMap/<init>(WorldServer)", "head PlayerChunkMap/<init>(WorldServer)", """
            public PlayerChunkMap(WorldServer worldserver, int viewDistance /* Spigot */) {
        """);
        source.replace("before PlayerChunkMap/<init>(WorldServer)/call a", "tail PlayerChunkMap/<init>(WorldServer)", """
                this.a(viewDistance); // Spigot
        """);
        source.replace("before PlayerChunkMap/flush()/block [3/7]", "before PlayerChunkMap/flush()/call b [1/3]", """
                    // CraftBukkit start - Use iterator
                    java.util.Iterator iterator = this.f.iterator();
                    while (iterator.hasNext()) {
                        playerchunkmap_playerchunk = (PlayerChunk) iterator.next();
        """);
        source.replace("head PlayerChunkMap/flush()/block [4/7]", "before PlayerChunkMap/flush()/call b [2/3]", """
                    java.util.Iterator iterator = this.e.iterator();
                    while (iterator.hasNext()) {
                        playerchunkmap_playerchunk = (PlayerChunk) iterator.next();
        """);
        source.insert("tail PlayerChunkMap/flush()/block [5/7]", """
                        iterator.remove();
                        // CraftBukkit end
        """);
        source.replace("PlayerChunkMap/flush()/call clear", """
                // this.e.clear(); //CraftBukkit - Removals are already covered
        """);
        source.insert("after PlayerChunkMap/flush()/call isEmpty", """
                    if (!wasNotEmpty) return; // CraftBukkit - Only do unload when we go from non-empty to empty
        """);
        source.insert("after PlayerChunkMap/flush()/if [3/3]", """
                    // CraftBukkit start
                    wasNotEmpty = false;
                } else {
                    wasNotEmpty = true;
        """);
        source.insert("after PlayerChunkMap/flush()/if [2/3]", """
                // CraftBukkit end
        """);
        source.insert("before PlayerChunkMap/flagDirty(BlockPosition)", """
            // CraftBukkit start - add method
            public final boolean isChunkInUse(int x, int z) {
                PlayerChunk pi = a(x, z, false);
                if (pi != null) {
                    return (pi.b.size() > 0);
                }
                return false;
            }
            // CraftBukkit end

        """);
        source.replace("before PlayerChunkMap/addPlayer(EntityPlayer)/k", "after PlayerChunkMap/addPlayer(EntityPlayer)/call a", """
                // CraftBukkit start - Load nearby chunks first
                List<ChunkCoordIntPair> chunkList = new LinkedList<ChunkCoordIntPair>();

                // PaperSpigot start - Player view distance API
                for (int k = i - entityplayer.viewDistance; k <= i + entityplayer.viewDistance; ++k) {
                    for (int l = j - entityplayer.viewDistance; l <= j + entityplayer.viewDistance; ++l) {
                // PaperSpigot end
                        chunkList.add(new ChunkCoordIntPair(k, l));
        """);
        source.insert("after PlayerChunkMap/addPlayer(EntityPlayer)/block [2/3]", """
        \s\s\s\s\s\s\s\s
                Collections.sort(chunkList, new ChunkCoordComparator(entityplayer));
                for (ChunkCoordIntPair pair : chunkList) {
                    this.a(pair.x, pair.z, true).a(entityplayer);
                }
                // CraftBukkit end
        """);
        source.replace("after PlayerChunkMap/b(EntityPlayer)/i", "after PlayerChunkMap/b(EntityPlayer)/j", """
                int j = entityplayer.viewDistance; // PaperSpigot - Player view distance API
        """);
        source.replace("before PlayerChunkMap/removePlayer(EntityPlayer)/k", "after PlayerChunkMap/removePlayer(EntityPlayer)/l", """
                // PaperSpigot start - Player view distance API
                for (int k = i - entityplayer.viewDistance; k <= i + entityplayer.viewDistance; ++k) {
                    for (int l = j - entityplayer.viewDistance; l <= j + entityplayer.viewDistance; ++l) {
                // PaperSpigot end
        """);
        source.replace("after PlayerChunkMap/movePlayer(EntityPlayer)/l", "after PlayerChunkMap/movePlayer(EntityPlayer)/i1", """
                    int i1 = entityplayer.viewDistance; // PaperSpigot - Player view distance API
        """);
        source.insert("after PlayerChunkMap/movePlayer(EntityPlayer)/k1", """
                    List<ChunkCoordIntPair> chunksToLoad = new LinkedList<ChunkCoordIntPair>(); // CraftBukkit
        """);
        source.replace("head PlayerChunkMap/movePlayer(EntityPlayer)/block [6/8]", "tail PlayerChunkMap/movePlayer(EntityPlayer)/block [6/8]", """
                                    chunksToLoad.add(new ChunkCoordIntPair(l1, i2)); // CraftBukkit
        """);
        source.insert("tail PlayerChunkMap/movePlayer(EntityPlayer)/block [3/8]", """

                        // CraftBukkit start - send nearest chunks first
                        Collections.sort(chunksToLoad, new ChunkCoordComparator(entityplayer));
                        for (ChunkCoordIntPair pair : chunksToLoad) {
                            this.a(pair.x, pair.z, true).a(entityplayer);
                        }

                        if (j1 > 1 || j1 < -1 || k1 > 1 || k1 < -1) {
                            Collections.sort(entityplayer.chunkCoordIntPairQueue, new ChunkCoordComparator(entityplayer));
                        }
                        // CraftBukkit end
        """);
        source.insert("before PlayerChunkMap/getFurthestViewableBlock(int)", """
            // PaperSpigot start - Player view distance API
            public void updateViewDistance(EntityPlayer player, int viewDistance) {
                viewDistance = MathHelper.clamp(viewDistance, 3, 32);
                if (viewDistance != player.viewDistance) {
                    int cx = (int) player.locX >> 4;
                    int cz = (int) player.locZ >> 4;

                    if (viewDistance - player.viewDistance > 0) {
                        for (int x = cx - viewDistance; x <= cx + viewDistance; ++x) {
                            for (int z = cz - viewDistance; z <= cz + viewDistance; ++z) {
                                PlayerChunkMap.PlayerChunk playerchunkmap_playerchunk = this.a(x, z, true);

                                if (!playerchunkmap_playerchunk.b.contains(player)) {
                                    playerchunkmap_playerchunk.a(player);
                                }
                            }
                        }
                    } else {
                        for (int x = cx - player.viewDistance; x <= cx + player.viewDistance; ++x) {
                            for (int z = cz - player.viewDistance; z <= cz + player.viewDistance; ++z) {
                                if (!this.a(x, z, cx, cz, viewDistance)) {
                                    this.a(x, z, true).b(player);
                                }
                            }
                        }
                    }

                    player.viewDistance = viewDistance;
                }
            }
            // PaperSpigot end

        """);
        source.insert("before PlayerChunkMap/PlayerChunk/<init>(int, int)", """
                // CraftBukkit start - add fields
                private final HashMap<EntityPlayer, Runnable> players = new HashMap<EntityPlayer, Runnable>();
                private boolean loaded = false;
                private Runnable loadedRunnable = new Runnable() {
                    public void run() {
                        PlayerChunk.this.loaded = true;
                    }
                };
                // CraftBukkit end

        """);
        source.replace("before PlayerChunkMap/PlayerChunk/<init>(int, int)/call a", "tail PlayerChunkMap/PlayerChunk/<init>(int, int)", """
                    PlayerChunkMap.this.a().chunkProviderServer.getChunkAt(i, j, loadedRunnable); // CraftBukkit
        """);
        source.replace("before PlayerChunkMap/PlayerChunk/a(EntityPlayer)", "head PlayerChunkMap/PlayerChunk/a(EntityPlayer)", """
                public void a(final EntityPlayer entityplayer) {  // CraftBukkit - added final to argument
        """);
        source.replace("PlayerChunkMap/PlayerChunk/a(EntityPlayer)/access chunkCoordIntPairQueue", """
                        // CraftBukkit start - use async chunk io
                        Runnable playerRunnable;
                        if (this.loaded) {
                            playerRunnable = null;
                            entityplayer.chunkCoordIntPairQueue.add(this.location);
                        } else {
                            playerRunnable = new Runnable() {
                                public void run() {
                                    entityplayer.chunkCoordIntPairQueue.add(PlayerChunk.this.location);
                                }
                            };
                            PlayerChunkMap.this.a().chunkProviderServer.getChunkAt(this.location.x, this.location.z, playerRunnable);
                        }

                        this.players.put(entityplayer, playerRunnable);
                        // CraftBukkit end
        """);
        source.insert("before PlayerChunkMap/PlayerChunk/b(EntityPlayer)/chunk", """
                        // CraftBukkit start - If we haven't loaded yet don't load the chunk just so we can clean it up
                        if (!this.loaded) {
                            ChunkIOExecutor.dropQueuedChunkLoad(PlayerChunkMap.this.a(), this.location.x, this.location.z, this.players.get(entityplayer));
                            this.b.remove(entityplayer);
                            this.players.remove(entityplayer);

                            if (this.b.isEmpty()) {
                                ChunkIOExecutor.dropQueuedChunkLoad(PlayerChunkMap.this.a(), this.location.x, this.location.z, this.loadedRunnable);
                                long i = (long) this.location.x + 2147483647L | (long) this.location.z + 2147483647L << 32;
                                PlayerChunkMap.this.d.remove(i);
                                PlayerChunkMap.this.f.remove(this);
                            }

                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("before PlayerChunkMap/PlayerChunk/b(EntityPlayer)/call remove [1/5]", """
                        this.players.remove(entityplayer); // CraftBukkit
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
        """);
    }
}
