package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutMount implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PacketPlayOutMount/<init>(Entity)/list", """
                List<Entity> list = entity.passengers; // Paper - do not create a copy of the list
        """);
    }
}
