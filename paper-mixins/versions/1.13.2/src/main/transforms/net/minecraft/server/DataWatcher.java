package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataWatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap; // Paper
        """);
        source.replace("after DataWatcher/c", "after DataWatcher/d", """
            private final Map<Integer, DataWatcher.Item<?>> d = new Int2ObjectOpenHashMap<>(); // Paper
        """);
        source.insert("after DataWatcher/set(DataWatcherObject<T>, T)", """

            // CraftBukkit start - add method from above
            public <T> void markDirty(DataWatcherObject<T> datawatcherobject) {
                this.b(datawatcherobject).a(true);
                this.g = true;
            }
            // CraftBukkit end
        """);
    }
}
