package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillageSiege implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("before VillageSiege/trySpawn(ServerLevel)/return", """
                        ServerInternalException.reportInternalException(exception); // Paper
        """);
    }
}
