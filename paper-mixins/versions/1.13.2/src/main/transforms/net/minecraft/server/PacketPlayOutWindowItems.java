package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutWindowItems implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail PacketPlayOutWindowItems/<init>()", """
            //Paper start
            @Override
            public boolean packetTooLarge(NetworkManager manager) {
                for (int i = 0 ; i < this.b.size() ; i++) {
                    manager.sendPacket(new PacketPlayOutSetSlot(this.a, i, this.b.get(i)));
                }
                return true;
            }
            // Paper end
        """);
    }
}
