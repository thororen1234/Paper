package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerTickList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ServerTickList/<init>(ServerLevel, Predicate<T>, Function<T, ResourceLocation>, Consumer<TickNextTickData<T>>)", "head ServerTickList/<init>(ServerLevel, Predicate<T>, Function<T, ResourceLocation>, Consumer<TickNextTickData<T>>)", """
            // Paper start - timings
            private final co.aikar.timings.Timing timingCleanup; // Paper
            private final co.aikar.timings.Timing timingTicking; // Paper

            public ServerTickList(ServerLevel world, Predicate<T> invalidObjPredicate, Function<T, ResourceLocation> idToName, Consumer<TickNextTickData<T>> tickConsumer, String timingsType) {
                this.timingCleanup = co.aikar.timings.WorldTimingsHandler.getTickList(world, timingsType + " - Cleanup");
                this.timingTicking = co.aikar.timings.WorldTimingsHandler.getTickList(world, timingsType + " - Ticking");
                // Paper end
        """);
        source.insert("before ServerTickList/tick()", """
            // Paper start
            public void nextTick() {}
            // Paper end
        """);
        source.insert("before ServerTickList/tick()/nextticklistentry", """
                    this.timingCleanup.startTiming(); // Paper
        """);
        source.insert("after ServerTickList/tick()/block [7/14]", """
                    this.timingCleanup.stopTiming(); // Paper
        """);
        source.insert("before ServerTickList/tick()/call popPush", """
                    this.timingTicking.startTiming(); // Paper
        """);
        source.insert("before ServerTickList/tick()/call pop", """
                    this.timingTicking.stopTiming(); // Paper
        """);
    }
}
