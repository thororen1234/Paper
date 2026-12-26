package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightEngineThreaded implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use com", """
        import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap; // Paper
        """);
        source.insert("after access ChunkSection", """
        import net.minecraft.world.level.chunk.ChunkStatus;
        """);
        source.replace("after LightEngineThreaded/b", "after LightEngineThreaded/d", """
            // Paper start
            private static final int MAX_PRIORITIES = PlayerChunkMap.GOLDEN_TICKET + 2;

            private boolean isChunkLightStatus(long pair) {
                PlayerChunk playerChunk = playerChunkMap.getVisibleChunk(pair);
                if (playerChunk == null) {
                    return false;
                }
                ChunkStatus status = PlayerChunk.getChunkStatus(playerChunk.getTicketLevel());
                return status != null && status.isAtLeastStatus(ChunkStatus.LIGHT);
            }

            static class ChunkLightQueue {
                public boolean shouldFastUpdate;
                java.util.ArrayDeque<Runnable> pre = new java.util.ArrayDeque<Runnable>();
                java.util.ArrayDeque<Runnable> post = new java.util.ArrayDeque<Runnable>();

                ChunkLightQueue(long chunk) {}
            }

            static class PendingLightTask {
                long chunkId;
                IntSupplier priority;
                Runnable pre;
                Runnable post;
                boolean fastUpdate;

                public PendingLightTask(long chunkId, IntSupplier priority, Runnable pre, Runnable post, boolean fastUpdate) {
                    this.chunkId = chunkId;
                    this.priority = priority;
                    this.pre = pre;
                    this.post = post;
                    this.fastUpdate = fastUpdate;
                }
            }


            // Retain the chunks priority level for queued light tasks
            class LightQueue {
                private int size = 0;
                private final Long2ObjectLinkedOpenHashMap<ChunkLightQueue>[] buckets = new Long2ObjectLinkedOpenHashMap[MAX_PRIORITIES];
                private final java.util.concurrent.ConcurrentLinkedQueue<PendingLightTask> pendingTasks = new java.util.concurrent.ConcurrentLinkedQueue<>();
                private final java.util.concurrent.ConcurrentLinkedQueue<Runnable> priorityChanges = new java.util.concurrent.ConcurrentLinkedQueue<>();

                private LightQueue() {
                    for (int i = 0; i < buckets.length; i++) {
                        buckets[i] = new Long2ObjectLinkedOpenHashMap<>();
                    }
                }

                public void changePriority(long pair, int currentPriority, int priority) {
                    this.priorityChanges.add(() -> {
                        ChunkLightQueue remove = this.buckets[currentPriority].remove(pair);
                        if (remove != null) {
                            ChunkLightQueue existing = this.buckets[Math.max(1, priority)].put(pair, remove);
                            if (existing != null) {
                                remove.pre.addAll(existing.pre);
                                remove.post.addAll(existing.post);
                            }
                        }
                    });
                }

                public final void addChunk(long chunkId, IntSupplier priority, Runnable pre, Runnable post) {
                    pendingTasks.add(new PendingLightTask(chunkId, priority, pre, post, true));
                    queueUpdate();
                }

                public final void add(long chunkId, IntSupplier priority, LightEngineThreaded.Update type, Runnable run) {
                    pendingTasks.add(new PendingLightTask(chunkId, priority, type == Update.PRE_UPDATE ? run : null, type == Update.POST_UPDATE ? run : null, false));
                }
                public final void add(PendingLightTask update) {
                    int priority = update.priority.getAsInt();
                    ChunkLightQueue lightQueue = this.buckets[priority].computeIfAbsent(update.chunkId, ChunkLightQueue::new);

                    if (update.pre != null) {
                        this.size++;
                        lightQueue.pre.add(update.pre);
                    }
                    if (update.post != null) {
                        this.size++;
                        lightQueue.post.add(update.post);
                    }
                    if (update.fastUpdate) {
                        lightQueue.shouldFastUpdate = true;
                    }
                }

                public final boolean isEmpty() {
                    return this.size == 0 && this.pendingTasks.isEmpty();
                }

                public final int size() {
                    return this.size;
                }

                public boolean poll(java.util.List<Runnable> pre, java.util.List<Runnable> post) {
                    PendingLightTask pending;
                    while ((pending = pendingTasks.poll()) != null) {
                        add(pending);
                    }
                    Runnable run;
                    while ((run = priorityChanges.poll()) != null) {
                        run.run();
                    }
                    boolean hasWork = false;
                    Long2ObjectLinkedOpenHashMap<ChunkLightQueue>[] buckets = this.buckets;
                    int priority = 0;
                    while (priority < MAX_PRIORITIES && !isEmpty()) {
                        Long2ObjectLinkedOpenHashMap<ChunkLightQueue> bucket = buckets[priority];
                        if (bucket.isEmpty()) {
                            priority++;
                            if (hasWork) {
                                return true;
                            } else {
                                continue;
                            }
                        }
                        ChunkLightQueue queue = bucket.removeFirst();
                        this.size -= queue.pre.size() + queue.post.size();
                        pre.addAll(queue.pre);
                        post.addAll(queue.post);
                        queue.pre.clear();
                        queue.post.clear();
                        hasWork = true;
                        if (queue.shouldFastUpdate) {
                            return true;
                        }
                    }
                    return hasWork;
                }
            }

            final LightQueue queue = new LightQueue();
            // Paper end
            private final PlayerChunkMap d; private final PlayerChunkMap playerChunkMap; // Paper
        """);
        source.replace("after LightEngineThreaded/<init>(ILightAccess, PlayerChunkMap, boolean, ThreadedMailbox<Runnable>, Mailbox<ChunkTaskQueueSorter.a<Runnable>>)/call super", "after LightEngineThreaded/<init>(ILightAccess, PlayerChunkMap, boolean, ThreadedMailbox<Runnable>, Mailbox<ChunkTaskQueueSorter.a<Runnable>>)/access d", """
                this.d = playerchunkmap; this.playerChunkMap = d; // Paper
        """);
        source.replace("head LightEngineThreaded/a(int, int, IntSupplier, LightEngineThreaded.Update, Runnable)", "tail LightEngineThreaded/a(int, int, IntSupplier, LightEngineThreaded.Update, Runnable)", """
                // Paper start - replace method
                this.queue.add(ChunkCoordIntPair.pair(i, j), intsupplier, lightenginethreaded_update, runnable);
                // Paper end
        """);
        source.replace("before LightEngineThreaded/a(IChunkAccess, boolean)/call b [1/3]", "before LightEngineThreaded/a(IChunkAccess, boolean)/array_type", """
                // Paper start
                //ichunkaccess.b(false); // Don't need to disable this
                long pair = chunkcoordintpair.pair();
                CompletableFuture<IChunkAccess> future = new CompletableFuture<>();
                IntSupplier prioritySupplier = playerChunkMap.getPrioritySupplier(pair);
                boolean[] skippedPre = {false};
                this.queue.addChunk(pair, prioritySupplier, SystemUtils.a(() -> {
                    if (!isChunkLightStatus(pair)) {
                        future.complete(ichunkaccess);
                        skippedPre[0] = true;
                        return;
                    }
                    // Paper end
        """);
        source.replace("LightEngineThreaded/a(IChunkAccess, boolean)/call c", """
                    // this.d.c(chunkcoordintpair); // Paper - move into post task below
        """);
        source.replace("after LightEngineThreaded/a(IChunkAccess, boolean)/plus", "after LightEngineThreaded/a(IChunkAccess, boolean)/access supplyAsync", """
                    // Paper start  - merge the 2 together
                }), () -> {
                    this.d.c(chunkcoordintpair); // Paper - release light tickets as post task to ensure they stay loaded until fully done
                    if (skippedPre[0]) return; // Paper - future's already complete
        """);
        source.replace("after LightEngineThreaded/a(IChunkAccess, boolean)/call b [3/3]", "after LightEngineThreaded/a(IChunkAccess, boolean)/use runnable", """
                    // Paper start
                    future.complete(ichunkaccess);
        """);
        source.insert("tail LightEngineThreaded/a(IChunkAccess, boolean)", """
                return future;
                // Paper end
        """);
        source.replace("head LightEngineThreaded/queueUpdate()", "before LightEngineThreaded/queueUpdate()/call b", """
                if ((!this.queue.isEmpty() || super.a()) && this.g.compareAndSet(false, true)) { // Paper
                    this.b.a((() -> { // Paper - decompile error
        """);
        source.insert("after LightEngineThreaded/queueUpdate()/call set", """
                        queueUpdate(); // Paper - if we still have work to do, do it!
        """);
        source.insert("before LightEngineThreaded/b()", """
            // Paper start - replace impl
            private final java.util.List<Runnable> pre = new java.util.ArrayList<>();
            private final java.util.List<Runnable> post = new java.util.ArrayList<>();
        """);
        source.replace("head LightEngineThreaded/b()", "after LightEngineThreaded/b()/if [1/2]", """
                if (queue.poll(pre, post)) {
                    pre.forEach(Runnable::run);
                    pre.clear();
                    super.a(Integer.MAX_VALUE, true, true);
                    post.forEach(Runnable::run);
                    post.clear();
                } else {
                    // might have level updates to go still
                    super.a(Integer.MAX_VALUE, true, true);
        """);
        source.replace("after LightEngineThreaded/b()/block [2/5]", "tail LightEngineThreaded/b()", """
                // Paper end
        """);
    }
}
