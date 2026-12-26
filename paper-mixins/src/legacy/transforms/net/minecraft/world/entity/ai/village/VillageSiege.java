package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillageSiege implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VillageSiege/trySpawn(ServerLevel)/return",
        //? if >= 1.20.4 {
            """
                        com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper - ServerExceptionEvent
        """);
        //?} else {
        /*    """
                        com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper
        """);
        *///?}
    }
}
