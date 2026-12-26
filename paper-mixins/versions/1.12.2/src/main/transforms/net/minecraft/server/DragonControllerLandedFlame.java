package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonControllerLandedFlame implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DragonControllerLandedFlame/c()/while_loop", "after DragonControllerLandedFlame/c()/call isEmpty", """
                    while (this.a.world.isEmpty(blockposition_mutableblockposition) && d2 > 0) { // Paper
        """);
    }
}
