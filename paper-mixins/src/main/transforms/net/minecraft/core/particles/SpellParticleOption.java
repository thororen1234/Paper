package io.papermc.paper.transforms.net.minecraft.core.particles;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpellParticleOption implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SpellParticleOption/color", "    public final int color; // Paper - public\n");
    }
}
