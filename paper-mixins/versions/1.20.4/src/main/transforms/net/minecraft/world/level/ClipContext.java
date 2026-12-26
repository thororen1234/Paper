package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClipContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ClipContext/to", "after ClipContext/fluid", """
            public final ClipContext.Block block; // Paper - optimise collisions - public
            public final ClipContext.Fluid fluid; // Paper - optimise collisions - public
        """);
    }
}
