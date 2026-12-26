package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.densityfunction;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ScopedDensityBuffer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ScopedDensityBuffer/<init>(DensityBufferArena, int, int)/size", """
            public ScopedDensityBuffer(final DensityBufferArena arena, final int capacity, final int size) { // Paper - optimise chunk generation - public
        """);
        source.replace("ScopedDensityBuffer/restore(int)/size", "    public void restore(final int size) { // Paper - optimise chunk generation - public\n");
        source.replace("ScopedDensityBuffer/incrementAge()/primitive_type", "    public int incrementAge() { // Paper - optimise chunk generation - public\n");
    }
}
