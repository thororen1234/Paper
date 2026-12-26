package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInTabComplete implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PacketPlayInTabComplete/a(PacketDataSerializer)/call i", "tail PacketPlayInTabComplete/a(PacketDataSerializer)", """
                this.b = packetdataserializer.e(2048);
        """);
    }
}
