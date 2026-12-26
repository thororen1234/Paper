package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LayerLightSectionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LayerLightSectionStorage/toMarkData", "after LayerLightSectionStorage/visibleSectionData", """
            protected volatile M e_visible; protected final Object visibleUpdateLock = new Object(); // Paper - diff on change, should be "visible" - force compile fail on usage change
        """);
        source.replace("before LayerLightSectionStorage/<init>(LightLayer, LightChunkGetter, M)/call copy", "tail LayerLightSectionStorage/<init>(LightLayer, LightChunkGetter, M)", """
                this.e_visible = lightData.copy(); // Paper - avoid copying light dat
                this.e_visible.disableCache(); // Paper - avoid copying light dat
        """);
        source.replace("head LayerLightSectionStorage/getDataLayer(long, boolean)/block", "tail LayerLightSectionStorage/getDataLayer(long, boolean)", """
                // Paper start - avoid copying light data
                if (cached) {
                    return this.getDataLayer(this.updatingSectionData, sectionPos);
                } else {
                    synchronized (this.visibleUpdateLock) {
                        return this.getDataLayer(this.e_visible, sectionPos);
                    }
                }
                // Paper end - avoid copying light data
        """);
        //? if < 1.18.2 {
        /*source.replace("before LayerLightSectionStorage/createDataLayer(long)/return", "tail LayerLightSectionStorage/createDataLayer(long)", """
                return dataLayer != null ? dataLayer : new DataLayer().markPoolSafe(); // Paper
        """);
        source.replace("LayerLightSectionStorage/queueSectionData(long, DataLayer, boolean)/call put", """
                    DataLayer remove = this.queuedSections.put(sectionPos, array); if (remove != null && remove.cleaner != null) remove.cleaner.run(); // Paper - clean up when removed
        """);
        source.replace("LayerLightSectionStorage/queueSectionData(long, DataLayer, boolean)/call remove", """
                    DataLayer remove = this.queuedSections.remove(sectionPos); if (remove != null && remove.cleaner != null) remove.cleaner.run(); // Paper - clean up when removed
        """);
        *///?}
        source.insert("before LayerLightSectionStorage/swapSectionMap()/call copy", """
                    synchronized (this.visibleUpdateLock) { // Paper - avoid copying light data
        """);
        source.replace("LayerLightSectionStorage/swapSectionMap()/assignment", """
                    this.e_visible = dataLayerStorageMap; // Paper - avoid copying light data
                    } // Paper - avoid copying light data
        """);
    }
}
