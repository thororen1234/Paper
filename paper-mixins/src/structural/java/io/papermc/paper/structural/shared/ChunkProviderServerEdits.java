package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class ChunkProviderServerEdits {

    private ChunkProviderServerEdits() {
    }

    public static void reportChunkSaves(final Source source) {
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
    }

    public static void trackChunkSaves(final Source source) {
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
    }
}
