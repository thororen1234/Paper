package io.papermc.paper.transforms.net.minecraft.network.protocol.status;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPing implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ServerPing/b()", """
            public ServerPingPlayerSample getPlayers() { return b(); } // Paper - OBFHELPER
        """);
        source.insert("before ServerPing/ServerPingPlayerSample/c()", """
                public GameProfile[] getSample() { return c(); } // Paper - OBFHELPER
        """);
        source.insert("before ServerPing/ServerPingPlayerSample/a(GameProfile[])", """
                public void setSample(GameProfile[] sample) { a(sample); } // Paper - OBFHELPER
        """);
    }
}
