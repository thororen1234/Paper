package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInResourcePackStatus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PacketPlayInResourcePackStatus/a", """
            public String a; // Paper - make public
        """);
    }
}
