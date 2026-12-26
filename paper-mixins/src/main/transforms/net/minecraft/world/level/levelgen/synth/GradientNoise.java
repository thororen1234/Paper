package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.synth;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GradientNoise implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GradientNoise/array_type [1/2]", """
            public static final GradientNoise.Gradient[] GRADIENT = new GradientNoise.Gradient[]{ // Paper - optimise chunk generation - public
        """);
        source.replace("GradientNoise/Gradient/x", "    public record Gradient(int x, int y, int z) { // Paper - optimise chunk generation - public\n");
    }
}
