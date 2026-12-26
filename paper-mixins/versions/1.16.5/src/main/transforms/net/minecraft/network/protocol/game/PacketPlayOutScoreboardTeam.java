package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutScoreboardTeam implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PacketPlayOutScoreboardTeam/b(PacketDataSerializer)/access e", "after PacketPlayOutScoreboardTeam/b(PacketDataSerializer)/access f", """
                    packetdataserializer.a(!com.destroystokyo.paper.PaperConfig.enablePlayerCollisions ? "never" : this.f); // Paper
        """);
    }
}
