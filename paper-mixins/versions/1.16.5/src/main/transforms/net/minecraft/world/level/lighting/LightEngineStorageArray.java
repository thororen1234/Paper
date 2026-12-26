package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightEngineStorageArray implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("before LightEngineStorageArray/b", "after LightEngineStorageArray/c", """
            // private final long[] b = new long[2]; // Paper - unused
            private final NibbleArray[] c = new NibbleArray[]{NibbleArray.EMPTY_NIBBLE_ARRAY, NibbleArray.EMPTY_NIBBLE_ARRAY}; private final NibbleArray[] cache = c; // Paper - OBFHELPER
        """);
        source.replace("after LightEngineStorageArray/d", "after LightEngineStorageArray/a", """
            protected final com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<NibbleArray> data; // Paper - avoid copying light data
            protected final boolean isVisible; // Paper - avoid copying light data
        """);
        source.replace("before LightEngineStorageArray/<init>(Long2ObjectOpenHashMap<NibbleArray>)", "before LightEngineStorageArray/<init>(Long2ObjectOpenHashMap<NibbleArray>)/call c", """
            // Paper start - faster lookups with less branching, use interface to avoid boxing instead of Function
            public final NibbleArrayAccess lookup;
            public interface NibbleArrayAccess {
                NibbleArray apply(long id);
            }
            // Paper end
            // Paper start - avoid copying light data
            protected LightEngineStorageArray(com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<NibbleArray> data, boolean isVisible) {
                if (isVisible) {
                    data.performUpdatesLockMap();
                }
                this.data = data;
                this.isVisible = isVisible;
                // Paper end - avoid copying light data
                // Paper start - faster lookups with less branching
                if (isVisible) {
                    lookup = data::getVisibleAsync;
                } else {
                    lookup = data.getUpdatingMap()::get; // jump straight the sub map
                }
                // Paper end
        """);
        source.replace("head LightEngineStorageArray/a(long)", "after LightEngineStorageArray/a(long)/call b", """
                if (this.isVisible) { throw new IllegalStateException("writing to visible data"); } // Paper - avoid copying light data
                NibbleArray updating = this.data.getUpdating(i); // Paper - pool nibbles
                NibbleArray nibblearray = new NibbleArray().markPoolSafe(updating.getCloneIfSet()); // Paper
                nibblearray.lightCacheKey = i; // Paper
                this.data.queueUpdate(i, nibblearray); // Paper - avoid copying light data - pool safe clone
                if (updating.cleaner != null) MCUtil.scheduleTask(2, updating.cleaner, "Light Engine Release"); // Paper - delay clean incase anything holding ref was still using it
        """);
        source.replace("head LightEngineStorageArray/b(long)", "tail LightEngineStorageArray/b(long)", """
                return lookup.apply(i) != null; // Paper - avoid copying light data
        """);
        source.replace("before LightEngineStorageArray/c(long)", "after LightEngineStorageArray/c(long)/if [1/4]", """
            // Paper start - less branching as we know we are using cache and updating
            public final NibbleArray getUpdatingOptimized(final long i) { // Paper - final
                final NibbleArray[] cache = this.cache;
                if (cache[0].lightCacheKey == i) return cache[0];
                if (cache[1].lightCacheKey == i) return cache[1];
        """);
        source.replace("before LightEngineStorageArray/c(long)/call get", "before LightEngineStorageArray/c(long)/if [3/4]", """
                final NibbleArray nibblearray = this.lookup.apply(i); // Paper - avoid copying light data
        """);
        source.replace("before LightEngineStorageArray/c(long)/if [4/4]", "before LightEngineStorageArray/c(long)/return [3/3]", """
                    cache[1] = cache[0];
                    cache[0] = nibblearray;
        """);
        source.insert("tail LightEngineStorageArray/c(long)", """
            }
            // Paper end

            @Nullable
            public final NibbleArray c(final long i) { // Paper - final
                // Paper start - optimize visible case or missed updating cases
                if (this.d) {
                    // short circuit to optimized
                    return getUpdatingOptimized(i);
                }

                return this.lookup.apply(i);
                // Paper end
        """);
        source.replace("after LightEngineStorageArray/d(long)/i", "tail LightEngineStorageArray/d(long)", """
                if (this.isVisible) { throw new IllegalStateException("writing to visible data"); } // Paper - avoid copying light data
                return (NibbleArray) this.data.queueRemove(i); // Paper - avoid copying light data
        """);
        source.replace("head LightEngineStorageArray/a(long, NibbleArray)", "tail LightEngineStorageArray/a(long, NibbleArray)", """
                if (this.isVisible) { throw new IllegalStateException("writing to visible data"); } // Paper - avoid copying light data
                nibblearray.lightCacheKey = i; // Paper
                this.data.queueUpdate(i, nibblearray); // Paper - avoid copying light data
        """);
        source.replace("after LightEngineStorageArray/c()/i", "after LightEngineStorageArray/c()/null_literal", """
                    // this.b[i] = Long.MAX_VALUE; // Paper - Unused
                    this.c[i] = NibbleArray.EMPTY_NIBBLE_ARRAY; // Paper
        """);
        source.replace("after LightEngineStorageArray/c()/for_loop", "tail LightEngineStorageArray/c()", "");
    }
}
