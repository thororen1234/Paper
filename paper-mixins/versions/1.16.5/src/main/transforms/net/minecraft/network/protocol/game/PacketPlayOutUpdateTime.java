package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutUpdateTime implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PacketPlayOutUpdateTime/a", """
            private long a; private final void setWorldAge(final long age) { this.a = age; } private final long getWorldAge() { return this.a; } // Paper - OBFHELPER
        """);
        source.insert("tail PacketPlayOutUpdateTime/<init>(long, long, boolean)", """
                // Paper start
                this.setWorldAge(this.getWorldAge() % 192000);
                // Paper end
        """);
    }
}
