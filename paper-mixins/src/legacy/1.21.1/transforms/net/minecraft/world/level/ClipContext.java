package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClipContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "ClipContext/fluid",
            //?} else {
            /*"after ClipContext/block", "after ClipContext/fluid",
            *///?}
            """
            public final ClipContext.Fluid fluid; // Paper - optimise collisions - public
        """);
    }
}
