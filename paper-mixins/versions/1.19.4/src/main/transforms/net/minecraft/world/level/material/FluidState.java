package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FluidState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FluidState/<init>(Fluid, ImmutableMap<Property<?>, Comparable<?>>, MapCodec<FluidState>)", """
            // Paper start
            protected final boolean isEmpty;
            // Paper end
        """);
        source.insert("tail FluidState/<init>(Fluid, ImmutableMap<Property<?>, Comparable<?>>, MapCodec<FluidState>)", """
                this.isEmpty = fluid.isEmpty(); // Paper - moved from isEmpty()
        """);
        source.replace("head FluidState/isEmpty()", "tail FluidState/isEmpty()", """
                return this.isEmpty; // Paper - moved into constructor
        """);
    }
}
