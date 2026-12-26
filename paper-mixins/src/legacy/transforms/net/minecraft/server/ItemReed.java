package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemReed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemReed/a", """
            public final Block a; // PAIL: private->public
        """);
    }
}
