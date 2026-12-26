package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BannerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BannerBlockEntity/use Component", "after BannerBlockEntity/name", """
            public Component name; // Paper - AT public
        """);
        source.replace("BannerBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)/call equals", """
                if (!this.patterns.equals(BannerPatternLayers.EMPTY) || serialisingForNetwork.get()) { // Paper - always send patterns to client
        """);
        source.replace("before BannerBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)/access patterns", "after BannerBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)/call ifPresent", """
                        .ifPresent(bannerPatternLayers -> this.setPatterns(bannerPatternLayers)); // CraftBukkit - apply limits
        """);
        source.insert("before BannerBlockEntity/getUpdateTag(HolderLookup.Provider)", """
            // Paper start - always send patterns to client
            ThreadLocal<Boolean> serialisingForNetwork = ThreadLocal.withInitial(() -> Boolean.FALSE);
        """);
        source.insert("head BannerBlockEntity/getUpdateTag(HolderLookup.Provider)/block", """
                final Boolean wasSerialisingForNetwork = serialisingForNetwork.get();
                try {
                    serialisingForNetwork.set(Boolean.TRUE);
        """);
        source.insert("tail BannerBlockEntity/getUpdateTag(HolderLookup.Provider)", """
                } finally {
                    serialisingForNetwork.set(wasSerialisingForNetwork);
                }
                // Paper end - always send patterns to client
        """);
        source.replace("BannerBlockEntity/applyImplicitComponents(BlockEntity.DataComponentInput)/access EMPTY", """
                this.setPatterns(componentInput.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)); // CraftBukkit - apply limits
        """);
        source.insert("tail BannerBlockEntity", """

            // CraftBukkit start
            public void setPatterns(BannerPatternLayers bannerPatternLayers) {
                if (bannerPatternLayers.layers().size() > 20) {
                    bannerPatternLayers = new BannerPatternLayers(java.util.List.copyOf(bannerPatternLayers.layers().subList(0, 20)));
                }
                this.patterns = bannerPatternLayers;
            }
            // CraftBukkit end
        """);
    }
}
