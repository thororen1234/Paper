package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInStruct implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PacketPlayInStruct/a(PacketDataSerializer)/access h", "before PacketPlayInStruct/a(PacketDataSerializer)/float_literal", """
                this.i = packetdataserializer.e(128); // Paper - Fix MC-148809, increase max character input to 128
        """);
    }
}
