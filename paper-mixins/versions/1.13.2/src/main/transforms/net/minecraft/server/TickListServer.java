package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TickListServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Predicate", """
        import org.bukkit.craftbukkit.util.HashTreeSet; // CraftBukkit
        """);
        source.replace("after TickListServer/c", "before TickListServer/f", """
            // protected final Set<NextTickListEntry<T>> nextTickListHash = Sets.newHashSet();
            protected final HashTreeSet<NextTickListEntry> nextTickList = new HashTreeSet<>(); // CraftBukkit - HashTreeSet
        """);
        source.replace("before TickListServer/<init>(WorldServer, Predicate<T>, Function<T, MinecraftKey>, Function<MinecraftKey, T>, Consumer<NextTickListEntry<T>>)", "head TickListServer/<init>(WorldServer, Predicate<T>, Function<T, MinecraftKey>, Function<MinecraftKey, T>, Consumer<NextTickListEntry<T>>)", """
            public TickListServer(WorldServer worldserver, Predicate<T> predicate, Function<T, MinecraftKey> function, Function<MinecraftKey, T> function1, Consumer<NextTickListEntry<T>> consumer, String timingsType) { // Paper
        """);
        source.insert("tail TickListServer/<init>(WorldServer, Predicate<T>, Function<T, MinecraftKey>, Function<MinecraftKey, T>, Consumer<NextTickListEntry<T>>)", """
                // Paper start
                timingCleanup = co.aikar.timings.WorldTimingsHandler.getTickList(worldserver, timingsType + " - Cleanup");
                timingTicking = co.aikar.timings.WorldTimingsHandler.getTickList(worldserver, timingsType + " - Ticking");
        """);
        source.insert("after TickListServer/<init>(WorldServer, Predicate<T>, Function<T, MinecraftKey>, Function<MinecraftKey, T>, Consumer<NextTickListEntry<T>>)", """
            private final co.aikar.timings.Timing timingCleanup; // Paper
            private final co.aikar.timings.Timing timingTicking; // Paper
            // Paper end
        """);
        source.replace("TickListServer/a()/not_equal_to", """
                if (false) { // CraftBukkit
        """);
        source.replace("head TickListServer/a()/block [4/11]", "tail TickListServer/a()/block [4/11]", """
                        // CraftBukkit start - If the server has too much to process over time, try to alleviate that
                        if (i > 20 * 65536) {
                            i = i / 20;
                        } else {
                            i = 65536;
                        }
                        // CraftBukkit end
        """);
        source.replace("after TickListServer/a()/call enter [1/2]", "after TickListServer/a()/nextticklistentry", """
                    timingCleanup.startTiming(); // Paper
                    NextTickListEntry<T> nextticklistentry; // CraftBukkit - decompile error
        """);
        source.replace("after TickListServer/a()/call remove [1/3]", "before TickListServer/a()/call add", """
                        // this.nextTickListHash.remove(nextticklistentry); // CraftBukkit - use nextTickList
        """);
        source.insert("after TickListServer/a()/for_loop", """
                    timingCleanup.stopTiming(); // Paper
        """);
        source.insert("before TickListServer/a()/iterator", """
                    timingTicking.startTiming(); // Paper
        """);
        source.insert("after TickListServer/a()/call clear", """
                    timingTicking.stopTiming(); // Paper
        """);
        source.replace("TickListServer/a(StructureBoundingBox, boolean)/access nextTickListHash", """
                                    // this.nextTickListHash.remove(nextticklistentry); // CraftBukkit - removed
        """);
        source.replace("head TickListServer/a(BlockPosition, T)", "tail TickListServer/a(BlockPosition, T)", """
                return this.nextTickList.contains(new NextTickListEntry<>(blockposition, t0)); // CraftBukkit
        """);
        source.replace("before TickListServer/c(BlockPosition, T, int, TickListPriority)/if", "before TickListServer/c(BlockPosition, T, int, TickListPriority)/access nextTickList", """
                // CraftBukkit - use nextTickList
                if (!this.nextTickList.contains(nextticklistentry)) {
        """);
    }
}
