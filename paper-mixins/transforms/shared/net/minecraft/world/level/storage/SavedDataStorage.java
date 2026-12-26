package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SavedDataStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SavedDataStorage/cache", """
            public final Map<SavedDataType<?>, Optional<SavedData>> cache = new java.util.concurrent.ConcurrentHashMap<>(); // Paper - Unload unused map data; changing a MapView can load its map, so a plugin unsafely doing that off the main thread must not corrupt the cache
        """);
        source.replace("SavedDataStorage/readTagFromDisk(Path, DataFixTypes, int)/call read", """
                            tag = ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTParser.nbtIoRead(dis); // Paper - Optimize NBT reading/writing
        """);
        source.replace("SavedDataStorage/scheduleSave()/greater_than", """
                if (false && taskCount > threads) { // Paper - Separate dimension data IO pool; just throw them into the fixed pool queue
        """);
        source.replace("SavedDataStorage/scheduleSave()/call getKey [2/2]", """
                                    .map(entry -> CompletableFuture.runAsync(() -> this.tryWrite(entry.getKey(), entry.getValue()), Util.DIMENSION_DATA_IO_POOL)) // Paper - Separate dimension data IO pool
        """);
        source.insert("before SavedDataStorage/saveAndJoin()", """
            // Paper start - Unload unused map data
            public boolean hasPendingWrites() {
                return !this.pendingWriteFuture.isDone();
            }
            // Paper end - Unload unused map data

        """);
    }
}
