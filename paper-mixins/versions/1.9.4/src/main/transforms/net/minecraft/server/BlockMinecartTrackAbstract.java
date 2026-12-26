package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMinecartTrackAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockMinecartTrackAbstract/b(World, BlockPosition)", """
            // PAIL: We stage this entire file just to unsynthetic this method. We should rename and AT it in future
        """);
    }
}
