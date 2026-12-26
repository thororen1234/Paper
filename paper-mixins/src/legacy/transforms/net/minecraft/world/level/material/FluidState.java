package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FluidState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FluidState/AMOUNT_FULL", """
            protected final boolean isEmpty; // Paper - Perf: moved from isEmpty()
        """);
        source.insert(
            //? if >= 1.20.6 {
            "tail FluidState/<init>(Fluid, Reference2ObjectArrayMap<Property<?>, Comparable<?>>, MapCodec<FluidState>)",
            //?} else {
            /*"tail FluidState/<init>(Fluid, ImmutableMap<Property<?>, Comparable<?>>, MapCodec<FluidState>)",
            *///?}
            """
                this.isEmpty = fluid.isEmpty(); // Paper - Perf: moved from isEmpty()
        """);
        source.replace("head FluidState/isEmpty()", "tail FluidState/isEmpty()", """
                return this.isEmpty; // Paper - Perf: moved into constructor
        """);
    }
}
