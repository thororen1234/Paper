package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkTaskScheduler implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ChunkTaskScheduler/b", "after ChunkTaskScheduler/c", """
            private final World c; private final World getWorld() { return this.c; } // Paper - OBFHELPER
        """);
        source.replace("after ChunkTaskScheduler/f", "head ChunkTaskScheduler/anonymous", """
            protected final Long2ObjectMap<Scheduler<ChunkCoordIntPair, ChunkStatus, ProtoChunk>.a> progressCache = new ExpiringMap<Scheduler<ChunkCoordIntPair, ChunkStatus, ProtoChunk>.a>(8192, 5000) { // Paper - protected
        """);
        source.replace("before ChunkTaskScheduler/anonymous/a(Scheduler<ChunkCoordIntPair, ChunkStatus, ProtoChunk>.a)/return", "tail ChunkTaskScheduler/anonymous/a(Scheduler<ChunkCoordIntPair, ChunkStatus, ProtoChunk>.a)", """
                    return !protochunk.ab_() /*&& !protochunk.h()*/; // Paper
        """);
        source.insert("after ChunkTaskScheduler/anonymous", """
            private final Long2ObjectMap<java.util.concurrent.CompletableFuture<Scheduler.a>> pendingSchedulers = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>(); // Paper
        """);
        source.insert("before ChunkTaskScheduler/a(ChunkCoordIntPair, boolean)", """
            // CraftBukkit start
            public void forcePolluteCache(ChunkCoordIntPair chunkcoordintpair) {
                this.progressCache.put(chunkcoordintpair.a(), new Scheduler.a(chunkcoordintpair, new ProtoChunk(chunkcoordintpair, ChunkConverter.a, this.getWorld()), ChunkStatus.EMPTY)); // Paper - Anti-Xray
            }
            // CraftBukkit end

        """);
        source.replace("before ChunkTaskScheduler/a(ChunkCoordIntPair, boolean)/synchronized", "after ChunkTaskScheduler/a(ChunkCoordIntPair, boolean)/i", """
                // Paper start - refactor a lot of this - avoid generating a chunk while holding lock on expiring map
                java.util.concurrent.CompletableFuture<Scheduler.a> pending = null;
                boolean created = false;
                long key = chunkcoordintpair.a();
                synchronized (pendingSchedulers) {
                    Scheduler.a existing = this.progressCache.get(key);
                    if (existing != null) {
                        return existing;
                    }
                    pending = this.pendingSchedulers.get(key);
                    if (pending == null) {
                        if (!flag) {
                            return null;
                        }
                        created = true;
                        pending = new java.util.concurrent.CompletableFuture<>();
                        pendingSchedulers.put(key, pending);
                    }
                }
                if (created) {
                    java.util.function.Function<Long, Scheduler.a> get = (i) -> {
                        // Paper end
        """);
        source.replace("ChunkTaskScheduler/a(ChunkCoordIntPair, boolean)/new ProtoChunk", """
                            return new Scheduler.a(chunkcoordintpair, new ProtoChunk(chunkcoordintpair, ChunkConverter.a, this.getWorld()), ChunkStatus.EMPTY); // Paper - Anti-Xray
        """);
        source.replace("after ChunkTaskScheduler/a(ChunkCoordIntPair, boolean)/if", "after ChunkTaskScheduler/a(ChunkCoordIntPair, boolean)/call get", """
                        // Paper start
                    };
                    Scheduler.a scheduler = get.apply(key);
                    progressCache.put(key, scheduler);
                    pending.complete(scheduler);
                    synchronized (pendingSchedulers) {
                        pendingSchedulers.remove(key);
                    }
                    return scheduler;
        """);
        source.insert("tail ChunkTaskScheduler/a(ChunkCoordIntPair, boolean)", """
                return pending.join();
                // Paper end
        """);
        source.insert("head ChunkTaskScheduler/a(BooleanSupplier)", """
                if (true) return; // Paper - we don't save proto chunks, and don't want to block thread
        """);
    }
}
