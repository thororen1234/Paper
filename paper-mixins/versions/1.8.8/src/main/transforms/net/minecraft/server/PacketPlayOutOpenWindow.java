package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutOpenWindow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PacketPlayOutOpenWindow/b(PacketDataSerializer)", "tail PacketPlayOutOpenWindow", "");
    }
}
