package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TickListServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TickListServer/<init>(WorldServer, Predicate<T>, Function<T, MinecraftKey>, Function<MinecraftKey, T>, Consumer<NextTickListEntry<T>>)", "head TickListServer/<init>(WorldServer, Predicate<T>, Function<T, MinecraftKey>, Function<MinecraftKey, T>, Consumer<NextTickListEntry<T>>)", """
            public TickListServer(WorldServer worldserver, Predicate<T> predicate, Function<T, MinecraftKey> function, Function<MinecraftKey, T> function1, Consumer<NextTickListEntry<T>> consumer, String timingsType) { // Paper
        """);
        source.insert("tail TickListServer/<init>(WorldServer, Predicate<T>, Function<T, MinecraftKey>, Function<MinecraftKey, T>, Consumer<NextTickListEntry<T>>)", """
                this.timingCleanup = co.aikar.timings.WorldTimingsHandler.getTickList(worldserver, timingsType + " - Cleanup");
                this.timingTicking = co.aikar.timings.WorldTimingsHandler.getTickList(worldserver, timingsType + " - Ticking");
        """);
        source.insert("after TickListServer/<init>(WorldServer, Predicate<T>, Function<T, MinecraftKey>, Function<MinecraftKey, T>, Consumer<NextTickListEntry<T>>)", """
            private final co.aikar.timings.Timing timingCleanup; // Paper
            private final co.aikar.timings.Timing timingTicking; // Paper
            // Paper end

            // Paper start
            protected void nextTick() {}
            // Paper end
        """);
        source.insert("head TickListServer/b()", """
                // Paper start - allow overriding
                this.tick();
            }
            public void tick() {
                // Paper end
        """);
        source.replace("before TickListServer/b()/if [1/5]", "before TickListServer/b()/new IllegalStateException", """
                if (false) { // CraftBukkit
        """);
        source.replace("head TickListServer/b()/block [4/12]", "tail TickListServer/b()/block [4/12]", """
                        // CraftBukkit start - If the server has too much to process over time, try to alleviate that
                        if (i > 20 * 65536) {
                            i = i / 20;
                        } else {
                            i = 65536;
                        }
                        // CraftBukkit end
        """);
        source.insert("before TickListServer/b()/nextticklistentry", """
                    this.timingCleanup.startTiming(); // Paper
        """);
        source.insert("after TickListServer/b()/block [5/12]", """
                    this.timingCleanup.stopTiming(); // Paper
        """);
        source.insert("before TickListServer/b()/call exitEnter", """
                    this.timingTicking.startTiming(); // Paper
        """);
        source.replace("TickListServer/b()/call b", """
                            this.a(nextticklistentry.a, (T) nextticklistentry.b(), 0); // CraftBukkit - decompile error
        """);
        source.insert("after TickListServer/b()/call exit", """
                    this.timingTicking.stopTiming(); // Paper
        """);
        source.insert("after TickListServer/b(BlockPosition, T)/t0", """
                // Paper start - allow overriding
                return this.isPendingTickThisTick(blockposition, t0);
            }
            public boolean isPendingTickThisTick(BlockPosition blockposition, T t0) {
                // Paper end
        """);
        source.insert("head TickListServer/a(Stream<NextTickListEntry<T>>)/block", """
                // Paper start - allow overriding
                this.scheduleAll(stream);
            }
            public void scheduleAll(Stream<NextTickListEntry<T>> stream) {
                // Paper end
        """);
        source.insert("head TickListServer/a(ChunkCoordIntPair, boolean, boolean)", """
                // Paper start - allow overriding
                return this.getEntriesInChunk(chunkcoordintpair, flag, flag1);
            }
            public List<NextTickListEntry<T>> getEntriesInChunk(ChunkCoordIntPair chunkcoordintpair, boolean flag, boolean flag1) {
                // Paper end
        """);
        source.insert("head TickListServer/a(StructureBoundingBox, boolean, boolean)", """
                // Paper start - allow overriding
                return this.getEntriesInBoundingBox(structureboundingbox, flag, flag1);
            }
            public List<NextTickListEntry<T>> getEntriesInBoundingBox(StructureBoundingBox structureboundingbox, boolean flag, boolean flag1) {
                // Paper end
        """);
        source.insert("head TickListServer/a(StructureBoundingBox, BlockPosition)", """
                // Paper start - allow overriding
                this.copy(structureboundingbox, blockposition);
            }
            public void copy(StructureBoundingBox structureboundingbox, BlockPosition blockposition) {
                // Paper end
        """);
        source.insert("head TickListServer/a(ChunkCoordIntPair)", """
                // Paper start - allow overriding
                return this.serialize(chunkcoordintpair);
            }
            public NBTTagList serialize(ChunkCoordIntPair chunkcoordintpair) {
                // Paper end
        """);
        source.insert("before TickListServer/a(Function<T, MinecraftKey>, Iterable<NextTickListEntry<T>>, long)", """
            public static <T> NBTTagList serialize(Function<T, MinecraftKey> function, Iterable<NextTickListEntry<T>> iterable, long i) { return TickListServer.a(function, iterable, i); } // Paper - OBFHELPER
        """);
        source.insert("after TickListServer/a(BlockPosition, T)/t0", """
                // Paper start - allow overriding
                return this.isScheduledForTick(blockposition, t0);
            }
            public boolean isScheduledForTick(BlockPosition blockposition, T t0) {
                // Paper end
        """);
        source.insert("after TickListServer/a(BlockPosition, T, int, TickListPriority)/i", """
                // Paper start - allow overriding
                this.schedule(blockposition, t0, i, ticklistpriority);
            }
            public void schedule(BlockPosition blockposition, T t0, int i, TickListPriority ticklistpriority) {
                // Paper end
        """);
        source.insert("head TickListServer/a()", """
                // Paper start - allow overriding
                return this.getTotalScheduledEntries();
            }
            public int getTotalScheduledEntries() {
                // Paper end
        """);
    }
}
