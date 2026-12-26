package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockLightSectionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BlockLightSectionStorage/<init>(LightChunkGetter)", "tail BlockLightSectionStorage/<init>(LightChunkGetter)", """
                super(LightLayer.BLOCK, chunkProvider, new BlockLightSectionStorage.BlockDataLayerStorageMap(new com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<>(), false)); // Paper - avoid copying light data
        """);
        source.replace("head BlockLightSectionStorage/BlockDataLayerStorageMap", "tail BlockLightSectionStorage/BlockDataLayerStorageMap/<init>(Long2ObjectOpenHashMap<DataLayer>)", """
                public BlockDataLayerStorageMap(com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<DataLayer> long2objectopenhashmap, boolean isVisible) { // Paper - avoid copying light data
                    super(long2objectopenhashmap, isVisible); // Paper - avoid copying light data
        """);
        source.replace("head BlockLightSectionStorage/BlockDataLayerStorageMap/copy()/block", "tail BlockLightSectionStorage/BlockDataLayerStorageMap/copy()", """
                    return new BlockDataLayerStorageMap(this.data, true); // Paper - avoid copying light data
        """);
    }
}
