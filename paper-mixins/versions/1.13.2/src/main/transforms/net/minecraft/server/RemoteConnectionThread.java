package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoteConnectionThread implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RemoteConnectionThread/a", "after RemoteConnectionThread/b", """
            protected IMinecraftServer b; protected IMinecraftServer getServer() { return b; } // Paper - OBFHELPER
        """);
        source.insert("before RemoteConnectionThread/d()", """
            protected int getPlayerCount() { return d(); } // Paper - OBFHELPER
        """);
    }
}
