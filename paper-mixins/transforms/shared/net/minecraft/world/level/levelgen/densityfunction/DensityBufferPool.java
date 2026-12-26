package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.densityfunction;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DensityBufferPool implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DensityBufferPool/maxAge", "    protected final int maxAge; // Paper - optimise chunk generation - protected\n");
    }
}
