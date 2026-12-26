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
    }
}
