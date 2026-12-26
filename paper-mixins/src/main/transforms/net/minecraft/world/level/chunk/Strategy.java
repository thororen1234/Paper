package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Strategy implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Strategy/SINGLE_VALUE_PALETTE_FACTORY", """
            public static final Palette.Factory SINGLE_VALUE_PALETTE_FACTORY = SingleValuePalette::create; // Paper - Anti-Xray
        """);
        source.replace("Strategy/HASHMAP_PALETTE_FACTORY", """
            private static final Palette.Factory HASHMAP_PALETTE_FACTORY = ca.spottedleaf.moonrise.patches.fast_palette.FastHashMapPalette::create; // Paper - optimise palette reads
        """);
    }
}
