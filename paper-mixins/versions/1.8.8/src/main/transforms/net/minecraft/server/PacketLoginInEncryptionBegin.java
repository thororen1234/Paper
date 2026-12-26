package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketLoginInEncryptionBegin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PacketLoginInEncryptionBegin/a(PacketDataSerializer)", "tail PacketLoginInEncryptionBegin/a(PacketDataSerializer)", """
                // Paper start
                this.a = packetdataserializer.readByteArray(256);
                this.b = packetdataserializer.readByteArray(256);
                // Paper end
        """);
        source.replace("after PacketLoginInEncryptionBegin/b(PrivateKey)", "tail PacketLoginInEncryptionBegin", "");
    }
}
