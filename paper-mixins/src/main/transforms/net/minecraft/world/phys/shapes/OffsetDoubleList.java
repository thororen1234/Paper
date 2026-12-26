package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OffsetDoubleList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before OffsetDoubleList/delegate", "after OffsetDoubleList/offset", """
            public final DoubleList delegate; // Paper - optimise collisions - public
            public final double offset; // Paper - optimise collisions - public
        """);
    }
}
