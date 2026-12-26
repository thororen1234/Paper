package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.densityfunction;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DensityBuffer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DensityBuffer/values", "    public final float[] values; // Paper - optimise chunk generation - public\n");
    }
}
