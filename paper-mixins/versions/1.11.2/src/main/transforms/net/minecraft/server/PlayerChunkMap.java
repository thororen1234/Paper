package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.PlayerChunkMapEdits;

public final class PlayerChunkMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access base", """
        import co.aikar.timings.Timing;
        """);
        source.insert("after use javax", """

        // CraftBukkit start
        import java.util.LinkedList;
        // CraftBukkit end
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
        source.insert("after PlayerChunkMap/flush()/assignment [5/7]", """
                    try (Timing ignored = world.timings.doChunkMapSortMissing.startTiming()) { // Paper
        """);
        source.insert("tail PlayerChunkMap/flush()/block [6/19]", """
                    } // Paper timing
        """);
        source.insert("after PlayerChunkMap/flush()/assignment [6/7]", """
                    try (Timing ignored = world.timings.doChunkMapSortSendToPlayers.startTiming()) { // Paper
        """);
        source.insert("tail PlayerChunkMap/flush()/block [7/19]", """
                    } // Paper timing
        """);
        source.replace("before PlayerChunkMap/flush()/k", "after PlayerChunkMap/flush()/l", """
                    try (Timing ignored = world.timings.doChunkMapPlayersNeedingChunks.startTiming()) { // Paper
                    // Spigot start
                    org.spigotmc.SlackActivityAccountant activityAccountant = this.world.getMinecraftServer().slackActivityAccountant;
                    activityAccountant.startActivity(0.5);
                    // Spigot end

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
        source.insert("tail PlayerChunkMap/flush()/block [8/19]", """

                    activityAccountant.endActivity(); // Spigot
                    } // Paper timing
        """);
        source.insert("before PlayerChunkMap/flush()/iterator2", """
                    try (Timing ignored = world.timings.doChunkMapPendingSendToPlayers.startTiming()) { // Paper
        """);
        source.insert("tail PlayerChunkMap/flush()/block [14/19]", """
                    } // Paper timing
        """);
        source.insert("before PlayerChunkMap/flush()/worldprovider", """
                    try (Timing ignored = world.timings.doChunkMapUnloadChunks.startTiming()) { // Paper
        """);
        source.insert("after PlayerChunkMap/flush()/if [14/14]", """
                    } // Paper timing
        """);
        source.insert("before PlayerChunkMap/flagDirty(BlockPosition)", """
            // CraftBukkit start - add method
            public final boolean isChunkInUse(int x, int z) {
                PlayerChunk pi = getChunk(x, z);
                if (pi != null) {
                    return (pi.c.size() > 0);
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
                    final int viewDistance = entityplayer.getViewDistance(); // Paper - Player view distance API
                    int i1 = Math.max(getViewDistance(), viewDistance); // Paper - Player view distance API

        """);
        source.insert("after PlayerChunkMap/movePlayer(EntityPlayer)/k1", """

                    List<ChunkCoordIntPair> chunksToLoad = new LinkedList<ChunkCoordIntPair>(); // CraftBukkit
        """);
        source.replace("after PlayerChunkMap/movePlayer(EntityPlayer)/i2", "after PlayerChunkMap/movePlayer(EntityPlayer)/call c", """
                                if (!this.a(l1, i2, k, l, viewDistance)) { // Paper - Player view distance API
                                    // this.c(l1, i2).a(entityplayer);
                                    chunksToLoad.add(new ChunkCoordIntPair(l1, i2)); // CraftBukkit
        """);
        source.insert("after PlayerChunkMap/movePlayer(EntityPlayer)/call e", """

                        // CraftBukkit start - send nearest chunks first
                        Collections.sort(chunksToLoad, new ChunkCoordComparator(entityplayer));
                        for (ChunkCoordIntPair pair : chunksToLoad) {
                            this.c(pair.x, pair.z).a(entityplayer);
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
        PlayerChunkMapEdits.addPlayerViewDistance(source);
        source.insert("head PlayerChunkMap/a(PlayerChunk)", """
                org.spigotmc.AsyncCatcher.catchOp("Async Player Chunk Add"); // Paper
        """);
        source.insert("head PlayerChunkMap/b(PlayerChunk)", """
                org.spigotmc.AsyncCatcher.catchOp("Async Player Chunk Remove"); // Paper
        """);
        source.replace("after PlayerChunkMap/b(PlayerChunk)/not_equal_to", "after PlayerChunkMap/b(PlayerChunk)/call unload", """
                    // Paper start - delay chunk unloads
                    if (world.paperConfig.delayChunkUnloadsBy <= 0) {
                        this.getWorld().getChunkProviderServer().unload(chunk);
                    } else {
                        chunk.scheduledForUnload = System.currentTimeMillis();
                    }
                    // Paper end
        """);
        PlayerChunkMapEdits.sortByDistance(source);
    }
}
