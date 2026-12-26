package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Fluid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Fluid/<init>(FluidType, ImmutableMap<IBlockState<?>, Comparable<?>>, MapCodec<Fluid>)", """
            // Paper start
            protected final boolean isEmpty;
            // Paper end
        """);
        source.insert("tail Fluid/<init>(FluidType, ImmutableMap<IBlockState<?>, Comparable<?>>, MapCodec<Fluid>)", """
                this.isEmpty = fluidtype.b(); // Paper - moved from isEmpty()
        """);
        source.replace("head Fluid/isEmpty()", "tail Fluid/isEmpty()", """
                return this.isEmpty; // Paper - moved into constructor
        """);
    }
}
