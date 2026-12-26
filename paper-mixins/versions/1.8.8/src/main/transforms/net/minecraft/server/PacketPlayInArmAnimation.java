package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInArmAnimation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail PacketPlayInArmAnimation/<init>()", """
            public long timestamp; // Spigot

        """);
        source.replace("tail PacketPlayInArmAnimation/a(PacketDataSerializer)", "head PacketPlayInArmAnimation/a(PacketDataSerializer)", """
            public void a(PacketDataSerializer packetdataserializer) throws IOException {
                timestamp = System.currentTimeMillis(); // Spigot
            }
        """);
        source.replace("after PacketPlayInArmAnimation/a(PacketListenerPlayIn)", "tail PacketPlayInArmAnimation", "");
    }
}
