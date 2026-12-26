package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataWatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.10.2 {
            "after use javax",
            //?} else {
            /*"before use org",
            *///?}
            """
        import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap; // Paper
        """);
        //? if >= 1.10.2 {
        source.replace("after DataWatcher/c", "after DataWatcher/d", """
            private final Map<Integer, DataWatcher.Item<?>> d = new Int2ObjectOpenHashMap<>(); // Paper
        """);
        //?} else {
        /*source.replace("after DataWatcher/b", "after DataWatcher/c", """
            private final Map<Integer, DataWatcher.Item<?>> c = new Int2ObjectOpenHashMap<>(); // Paper
        """);
        *///?}
        source.replace("before DataWatcher/register(DataWatcherObject<T>, T)", "head DataWatcher/register(DataWatcherObject<T>, T)", """
            public <T> void register(DataWatcherObject<T> datawatcherobject, Object t0) { // CraftBukkit T -> Object
        """);
        source.replace("before DataWatcher/registerObject(DataWatcherObject<T>, T)", "head DataWatcher/registerObject(DataWatcherObject<T>, T)", """
            private <T> void registerObject(DataWatcherObject<T> datawatcherobject, Object t0) { // CraftBukkit Object
        """);
    }
}
