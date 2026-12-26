package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Configuration implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Configuration/Simple/createPalette(Strategy<T>, List<T>)/call create", """
                    // Paper start - optimise palette reads
                    // Force use of hash palette everywhere to eliminate indirection during palette use.
                    // The hash palette will internally switch to a linear lookup under a given threshold
                    // for Palette#idFor calls, preserving linear performance.
                    return ca.spottedleaf.moonrise.patches.fast_palette.FastHashMapPalette.create(this.bits, paletteEntries);
                    // Paper end - optimise palette reads
        """);
    }
}
