package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SkyLightSectionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head SkyLightSectionStorage/<init>(LightChunkGetter)", "tail SkyLightSectionStorage/<init>(LightChunkGetter)", """
                super(LightLayer.SKY, chunkProvider, new SkyLightSectionStorage.SkyDataLayerStorageMap(new com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<>(), new com.destroystokyo.paper.util.map.QueuedChangesMapLong2Int(), Integer.MAX_VALUE, false)); // Paper - avoid copying light data
        """);
        source.replace("after SkyLightSectionStorage/getLightValue(long, boolean)/i", "after SkyLightSectionStorage/getLightValue(long, boolean)/j",
        //? if >= 1.18.2 {
            """
                synchronized (this.visibleUpdateLock) { // Paper - avoid copying light data
                SkyLightSectionStorage.SkyDataLayerStorageMap skyDataLayerStorageMap = (SkyLightSectionStorage.SkyDataLayerStorageMap) this.e_visible; // Paper - avoid copying light data - must be after lock acquire
                int j = skyDataLayerStorageMap.otherData.getVisibleAsync(SectionPos.getZeroNode(l)); // Paper - avoid copying light data
        """);
        //?} else {
        /*    """
                synchronized (this.visibleUpdateLock) { // Paper - avoid copying light data
                SkyLightSectionStorage.SkyDataLayerStorageMap skyDataLayerStorageMap = (SkyLightSectionStorage.SkyDataLayerStorageMap) this.e_visible; // Paper - avoid copying light data - must be after lock acquire
                int j = skyDataLayerStorageMap.otherData.getVisibleAsync(SectionPos.getZeroNode(m)); // Paper - avoid copying light data
        """);
        *///?}
        source.insert("tail SkyLightSectionStorage/getLightValue(long, boolean)", """
                } // Paper - avoid copying light data
        """);
        source.replace("after SkyLightSectionStorage/onNodeAdded(long)/assignment", "after SkyLightSectionStorage/onNodeAdded(long)/call defaultReturnValue", """
                    (this.updatingSectionData).otherData.queueDefaultReturnValue((this.updatingSectionData).currentLowestY); // Paper - avoid copying light data
        """);
        source.replace("after SkyLightSectionStorage/onNodeAdded(long)/l", "after SkyLightSectionStorage/onNodeAdded(long)/j", """
                int j = (this.updatingSectionData).otherData.getUpdating(l); // Paper - avoid copying light data
        """);
        source.replace("after SkyLightSectionStorage/onNodeAdded(long)/less_than", "after SkyLightSectionStorage/onNodeAdded(long)/call put", """
                    (this.updatingSectionData).otherData.queueUpdate(l, i + 1); // Paper - avoid copying light data
        """);
        source.replace("after SkyLightSectionStorage/onNodeRemoved(long)/i", "before SkyLightSectionStorage/onNodeRemoved(long)/m", """
                if ((this.updatingSectionData).otherData.getUpdating(l) == i + 1) { // Paper - avoid copying light data
        """);
        source.replace("SkyLightSectionStorage/onNodeRemoved(long)/call put", """
                        (this.updatingSectionData).otherData.queueUpdate(l, i + 1); // Paper - avoid copying light data
        """);
        source.replace("SkyLightSectionStorage/onNodeRemoved(long)/call remove", """
                        (this.updatingSectionData).otherData.queueRemove(l); // Paper - avoid copying light data
        """);
        source.replace("SkyLightSectionStorage/enableLightSources(long, boolean)/i", """
                    int i = (this.updatingSectionData).otherData.getUpdating(columnPos); // Paper - avoid copying light data
        """);
        source.replace("after SkyLightSectionStorage/createDataLayer(long)/l", "after SkyLightSectionStorage/createDataLayer(long)/i", """
                    int i = (this.updatingSectionData).otherData.getUpdating(SectionPos.getZeroNode(sectionPos)); // Paper - avoid copying light data
        """);
        //? if < 1.18.2 {
        /*source.replace("SkyLightSectionStorage/createDataLayer(long)/new DataLayer", """
                        return new DataLayer().markPoolSafe(); // Paper - mark pool use as safe (no auto cleaner)
        """);
        source.replace("after SkyLightSectionStorage/repeatFirstLayer(DataLayer)/call isEmpty", "tail SkyLightSectionStorage/repeatFirstLayer(DataLayer)/block [2/4]", """
                    return new DataLayer().markPoolSafe(); // Paper - mark pool use as safe (no auto cleaner)
        """);
        source.replace("before SkyLightSectionStorage/repeatFirstLayer(DataLayer)/return [2/2]", "tail SkyLightSectionStorage/repeatFirstLayer(DataLayer)/block [3/4]", """
                    return new DataLayer(cs).markPoolSafe(cs); // Paper - mark pool use as safe (no auto cleaner)
        """);
        source.replace("before SkyLightSectionStorage/markNewInconsistencies(LayerLightEngine<SkyLightSectionStorage.SkyDataLayerStorageMap, ?>, boolean, boolean)/call fill", "before SkyLightSectionStorage/markNewInconsistencies(LayerLightEngine<SkyLightSectionStorage.SkyDataLayerStorageMap, ?>, boolean, boolean)/j", """
                                    Arrays.fill(this.getDataLayer(l, true).asBytesPoolSafe(), (byte)-1); // Paper
        """);
        *///?}
        source.replace("after SkyLightSectionStorage/isAboveData(long)/l", "after SkyLightSectionStorage/isAboveData(long)/i", """
                int i = (this.updatingSectionData).otherData.getUpdating(l); // Paper - avoid copying light data
        """);
        source.replace("SkyLightSectionStorage/SkyDataLayerStorageMap/topSections", """
                private final com.destroystokyo.paper.util.map.QueuedChangesMapLong2Int otherData; // Paper - avoid copying light data
        """);
        source.replace("before SkyLightSectionStorage/SkyDataLayerStorageMap/<init>(Long2ObjectOpenHashMap<DataLayer>, Long2IntOpenHashMap, int)", "after SkyLightSectionStorage/SkyDataLayerStorageMap/<init>(Long2ObjectOpenHashMap<DataLayer>, Long2IntOpenHashMap, int)/call defaultReturnValue", """
                // Paper start - avoid copying light data
                public SkyDataLayerStorageMap(com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<DataLayer> arrays, com.destroystokyo.paper.util.map.QueuedChangesMapLong2Int columnToTopSection, int minSectionY, boolean isVisible) {
                    super(arrays, isVisible);
                    this.otherData = columnToTopSection;
                    otherData.queueDefaultReturnValue(minSectionY);
                    // Paper end
        """);
        source.replace("head SkyLightSectionStorage/SkyDataLayerStorageMap/copy()/block", "tail SkyLightSectionStorage/SkyDataLayerStorageMap/copy()", """
                    this.otherData.performUpdatesLockMap(); // Paper - avoid copying light data
                    return new SkyLightSectionStorage.SkyDataLayerStorageMap(this.data, this.otherData, this.currentLowestY, true); // Paper - avoid copying light data
        """);
    }
}
