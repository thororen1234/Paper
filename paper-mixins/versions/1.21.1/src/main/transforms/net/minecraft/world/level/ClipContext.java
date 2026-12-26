package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClipContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ClipContext/block", "after ClipContext/fluid", """
            public final ClipContext.Fluid fluid; // Paper - optimise collisions - public
        """);
    }
}
