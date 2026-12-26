package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BannerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BannerBlockEntity/saveAdditional(ValueOutput)/call equals", """
                if (!this.patterns.equals(BannerPatternLayers.EMPTY) || serialisingForNetwork.get()) { // Paper - always send patterns to client
        """);
        source.replace("BannerBlockEntity/loadAdditional(ValueInput)/call read", """
                this.setPatterns(input.read("patterns", BannerPatternLayers.CODEC).orElse(BannerPatternLayers.EMPTY)); // CraftBukkit - apply limits
        """);
        if (source.version().equals("26.3")) {
            source.insert("before BannerBlockEntity/getUpdateTag(HolderLookup.Provider)", """
                // Paper start - always send patterns to client
                ThreadLocal<Boolean> serialisingForNetwork = ThreadLocal.withInitial(() -> Boolean.FALSE);
            """);
            source.insert("before BannerBlockEntity/getUpdateTag(HolderLookup.Provider)/call saveWithoutMetadata", """
                    final Boolean wasSerialisingForNetwork = serialisingForNetwork.get();
                    try {
                        serialisingForNetwork.set(Boolean.TRUE);
            """);
            source.insert("after BannerBlockEntity/getUpdateTag(HolderLookup.Provider)/call saveWithoutMetadata", """
                    } finally {
                        serialisingForNetwork.set(wasSerialisingForNetwork);
                    }
                    // Paper end - always send patterns to client
            """);
        } else {
            source.insert("before BannerBlockEntity/getUpdateTag(HolderGetter.Provider)", """
                // Paper start - always send patterns to client
                ThreadLocal<Boolean> serialisingForNetwork = ThreadLocal.withInitial(() -> Boolean.FALSE);
            """);
            source.insert("before BannerBlockEntity/getUpdateTag(HolderGetter.Provider)/call saveWithoutMetadata", """
                    final Boolean wasSerialisingForNetwork = serialisingForNetwork.get();
                    try {
                        serialisingForNetwork.set(Boolean.TRUE);
            """);
            source.insert("after BannerBlockEntity/getUpdateTag(HolderGetter.Provider)/call saveWithoutMetadata", """
                    } finally {
                        serialisingForNetwork.set(wasSerialisingForNetwork);
                    }
                    // Paper end - always send patterns to client
            """);
        }
        source.replace("BannerBlockEntity/applyImplicitComponents(DataComponentGetter)/call getOrDefault", """
                this.setPatterns(components.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)); // CraftBukkit - apply limits
        """);
        source.insert("after BannerBlockEntity/removeComponentsFromTag(ValueOutput)", """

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
