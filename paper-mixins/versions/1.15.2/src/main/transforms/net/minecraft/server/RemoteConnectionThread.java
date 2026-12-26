package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoteConnectionThread implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RemoteConnectionThread/a", "after RemoteConnectionThread/b", """
            protected final IMinecraftServer b; protected IMinecraftServer getServer() { return this.b; } // Paper - OBFHELPER
        """);
        source.insert("before RemoteConnectionThread/d()", """
            protected int getPlayerCount() { return this.d(); } // Paper - OBFHELPER
        """);
    }
}
