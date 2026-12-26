package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BannerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BannerBlockEntity/annotation", "after BannerBlockEntity/name", """
            public Component name; // Paper - public
        """);
        source.replace("before BannerBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)/call equals", "before BannerBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)/call put", """
                if (!this.patterns.equals(BannerPatternLayers.EMPTY) || serialisingForNetwork.get()) { // Paper - always send patterns to client
        """);
        source.insert("before BannerBlockEntity/getUpdateTag(HolderLookup.Provider)", """
            // Paper start - always send patterns to client
            ThreadLocal<Boolean> serialisingForNetwork = ThreadLocal.withInitial(() -> Boolean.FALSE);
        """);
        source.replace("head BannerBlockEntity/getUpdateTag(HolderLookup.Provider)/block", "tail BannerBlockEntity/getUpdateTag(HolderLookup.Provider)", """
                final Boolean wasSerialisingForNetwork = serialisingForNetwork.get();
                try {
                    serialisingForNetwork.set(Boolean.TRUE);
                    return this.saveWithoutMetadata(registryLookup);
                } finally {
                    serialisingForNetwork.set(wasSerialisingForNetwork);
                }
                // Paper end - always send patterns to client
        """);
    }
}
