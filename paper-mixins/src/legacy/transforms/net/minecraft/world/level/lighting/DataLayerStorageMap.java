package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataLayerStorageMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DataLayerStorageMap/map", """
            protected final com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<DataLayer> data; // Paper - avoid copying light data
            protected final boolean isVisible; // Paper - avoid copying light data
            java.util.function.Function<Long, DataLayer> lookup; // Paper - faster branchless lookup
        """);
        source.replace("before DataLayerStorageMap/<init>(Long2ObjectOpenHashMap<DataLayer>)", "before DataLayerStorageMap/<init>(Long2ObjectOpenHashMap<DataLayer>)/call clearCache", """
            // Paper start - avoid copying light data
            protected DataLayerStorageMap(com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<DataLayer> data, boolean isVisible) {
                if (isVisible) {
                    data.performUpdatesLockMap();
                }
                this.data = data;
                this.isVisible = isVisible;
                if (isVisible) {
                    lookup = data::getVisibleAsync;
                } else {
                    lookup = data::getUpdating;
                }
                // Paper end - avoid copying light data
        """);
        source.replace("head DataLayerStorageMap/copyDataLayer(long)", "after DataLayerStorageMap/copyDataLayer(long)/call put",
        //? if >= 1.18.2 {
            """
                if (this.isVisible) { throw new IllegalStateException("writing to visible data"); } // Paper - avoid copying light data
                this.data.queueUpdate(pos, ((DataLayer) this.data.getUpdating(pos)).copy()); // Paper - avoid copying light data
        """);
        //?} else {
        /*    """
                if (this.isVisible) { throw new IllegalStateException("writing to visible data"); } // Paper - avoid copying light data
                DataLayer updating = this.data.getUpdating(pos); // Paper - pool nibbles
                this.data.queueUpdate(pos, new DataLayer().markPoolSafe(updating.getCloneIfSet())); // Paper - avoid copying light data - pool safe clone
                if (updating.cleaner != null) net.minecraft.server.MCUtil.scheduleTask(2, updating.cleaner, "Light Engine Release"); // Paper - delay clean incase anything holding ref was still using it
        """);
        *///?}
        source.replace("head DataLayerStorageMap/hasLayer(long)", "tail DataLayerStorageMap/hasLayer(long)", """
                return lookup.apply(chunkPos) != null; // Paper - avoid copying light data
        """);
        source.replace("head DataLayerStorageMap/getLayer(long)", "after DataLayerStorageMap/getLayer(long)/chunkPos", """
            public final DataLayer getLayer(long chunkPos) { // Paper - final
        """);
        source.replace("DataLayerStorageMap/getLayer(long)/call get", """
                DataLayer dataLayer = lookup.apply(chunkPos); // Paper - avoid copying light data
        """);
        source.replace("head DataLayerStorageMap/removeLayer(long)/block", "tail DataLayerStorageMap/removeLayer(long)", """
                if (this.isVisible) { throw new IllegalStateException("writing to visible data"); } // Paper - avoid copying light data
                return (DataLayer) this.data.queueRemove(chunkPos); // Paper - avoid copying light data
        """);
        source.replace("head DataLayerStorageMap/setLayer(long, DataLayer)", "tail DataLayerStorageMap/setLayer(long, DataLayer)", """
                if (this.isVisible) { throw new IllegalStateException("writing to visible data"); } // Paper - avoid copying light data
                this.data.queueUpdate(pos, data); // Paper - avoid copying light data
        """);
    }
}
