package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ChunkMap/put(long, Chunk)", "after ChunkMap/put(long, Chunk)/chunk1", """
                org.spigotmc.AsyncCatcher.catchOp("Async Chunk put"); // Paper
                chunk.world.timings.syncChunkLoadPostTimer.startTiming(); // Paper
                lastChunkByPos = chunk; // Paper
                // Paper start
                Chunk chunk1;
                synchronized (this) {
                    // synchronize so any async gets are safe
                    chunk1 = (Chunk) super.put(i, chunk);
                }
                if (chunk1 == null) { // Paper - we should never be overwriting chunks
                // Paper end
        """);
        source.replace("after ChunkMap/put(long, Chunk)/l", "after ChunkMap/put(long, Chunk)/chunk2", """
                            Chunk chunk2 = (Chunk) super.get(l);  // Paper - use super to avoid polluting last access cache
        """);
        source.insert("before ChunkMap/put(long, Chunk)/return", """
                // CraftBukkit start
                // Update neighbor counts
                for (int x = -2; x < 3; x++) {
                    for (int z = -2; z < 3; z++) {
                        if (x == 0 && z == 0) {
                            continue;
                        }

                        Chunk neighbor = super.get(ChunkCoordIntPair.a(chunkcoordintpair.x + x, chunkcoordintpair.z + z)); // Paper - use super to avoid polluting last access cache
                        if (neighbor != null) {
                            neighbor.setNeighborLoaded(-x, -z);
                            chunk.setNeighborLoaded(x, z);
                        }
                    }
                    // Paper start
                } } else {
                    a.error("Overwrote existing chunk! (" + chunk.world.getWorld().getName() + ":" + chunk.locX+"," + chunk.locZ + ")", new IllegalStateException());
                }
                // Paper end
                // Paper start - if this is a spare chunk (not part of any players view distance), go ahead and queue it for unload.
                if (!((WorldServer)chunk.world).getPlayerChunkMap().isChunkInUse(chunk.locX, chunk.locZ)) {
                    if (chunk.world.paperConfig.delayChunkUnloadsBy > 0) {
                        chunk.scheduledForUnload = System.currentTimeMillis();
                    } else {
                        ((WorldServer) chunk.world).getChunkProvider().unload(chunk);
                    }
                }
                // Paper end
                chunk.world.timings.syncChunkLoadPostTimer.stopTiming(); // Paper
                // CraftBukkit end

        """);
        source.replace("head ChunkMap/put(Long, Chunk)", "tail ChunkMap/put(Long, Chunk)", """
                return MCUtil.ensureMain("Chunk Put", () -> this.put(olong.longValue(), chunk)); // Paper
        """);
        source.replace("head ChunkMap/remove(long)", "after ChunkMap/remove(long)/chunk", """
                // Paper start
                org.spigotmc.AsyncCatcher.catchOp("Async Chunk remove");
                Chunk chunk;
                synchronized (this) {
                    // synchronize so any async gets are safe
                    chunk = super.remove(i);
                }
                if (chunk != null) { // Paper - don't decrement if we didn't remove anything
                // Paper end
        """);
        source.replace("ChunkMap/remove(long)/chunk1", """
                            Chunk chunk1 = (Chunk) super.get(ChunkCoordIntPair.a(j, k)); // Paper - use super to avoid polluting last access cache
        """);
        source.insert("before ChunkMap/remove(long)/return", """
                // Paper start
                } // close if (chunk != null)
                if (lastChunkByPos != null && i == lastChunkByPos.chunkKey) {
                    lastChunkByPos = null;
                }
        """);
        source.insert("after ChunkMap/remove(long)", """
            private Chunk lastChunkByPos = null;

            @Override
            public Chunk get(long l) {
                if (MCUtil.isMainThread()) {
                    if (lastChunkByPos != null && l == lastChunkByPos.chunkKey) {
                        return lastChunkByPos;
                    }
                    final Chunk chunk = super.get(l);
                    return chunk != null ? (lastChunkByPos = chunk) : null;
                } else {
                    synchronized (this) {
                        return super.get(l);
                    }
                }
            }
            // Paper end
        """);
        source.replace("head ChunkMap/remove(Object)", "tail ChunkMap/remove(Object)", """
                return MCUtil.ensureMain("Chunk Remove", () -> this.remove(((Long) object).longValue())); // Paper
        """);
    }
}
